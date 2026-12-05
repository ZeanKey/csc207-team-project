package view;

import interface_adapter.ViewManagerModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that ViewManager switches pages and calls "on shown" every time
 * (README "View Architecture", rule 3).
 */
class ViewManagerTest {

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JPanel firstPage = new JPanel();
    private final JPanel secondPage = new JPanel();
    private int secondPageShownCount;
    private final List<Boolean> shownOnSwingThread = new ArrayList<>();

    @BeforeEach
    void setUp() {
        final ViewManager viewManager =
                new ViewManager(cardPanel, cardLayout, viewManagerModel);
        viewManager.addView("first", firstPage, () -> { });
        viewManager.addView("second", secondPage, () -> {
            secondPageShownCount++;
            shownOnSwingThread.add(SwingUtilities.isEventDispatchThread());
        });
    }

    @Test
    void showsTheRequestedPage() {
        show("second");

        assertTrue(secondPage.isVisible());
        assertFalse(firstPage.isVisible());
        assertEquals("second", viewManagerModel.getState());
    }

    @Test
    void runsOnShownEveryTimeThePageBecomesVisible() {
        show("second");
        show("first");
        show("second");

        assertEquals(2, secondPageShownCount);
    }

    @Test
    void switchFromAnotherThreadRunsOnTheSwingThread() {
        show("second");

        assertEquals(List.of(true), shownOnSwingThread);
    }

    @Test
    void switchOnTheSwingThreadHappensRightAway() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            viewManagerModel.setState("second");
            viewManagerModel.firePropertyChanged();
            assertTrue(secondPage.isVisible());
        });

        assertEquals(List.of(true), shownOnSwingThread);
    }

    @Test
    void queuedSwitchIsSkippedWhenANewerSwitchHappenedFirst() throws Exception {
        final CountDownLatch swingThreadBusy = new CountDownLatch(1);
        SwingUtilities.invokeLater(() -> {
            try {
                swingThreadBusy.await(5, TimeUnit.SECONDS);
            }
            catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        });
        // A user click on "first", already waiting in the Swing queue.
        SwingUtilities.invokeLater(() -> {
            viewManagerModel.setState("first");
            viewManagerModel.firePropertyChanged();
        });
        // A background switch to "second", queued after the click.
        viewManagerModel.setState("second");
        viewManagerModel.firePropertyChanged();

        swingThreadBusy.countDown();
        SwingUtilities.invokeAndWait(() -> { });

        assertEquals("first", viewManagerModel.getState());
        assertTrue(firstPage.isVisible());
        assertFalse(secondPage.isVisible());
        assertEquals(0, secondPageShownCount);
    }

    @Test
    void stateCannotChangeWhileAnotherThreadHoldsTheModel() throws Exception {
        final CountDownLatch locked = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final Thread holder = new Thread(() -> {
            synchronized (viewManagerModel) {
                locked.countDown();
                try {
                    release.await(5, TimeUnit.SECONDS);
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        holder.start();
        assertTrue(locked.await(5, TimeUnit.SECONDS));
        final Thread writer = new Thread(() -> viewManagerModel.setState("second"));
        writer.start();

        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (writer.getState() != Thread.State.BLOCKED && System.nanoTime() < deadline) {
            Thread.onSpinWait();
        }
        assertEquals(Thread.State.BLOCKED, writer.getState());

        release.countDown();
        writer.join(5000);
        holder.join(5000);
        assertEquals("second", viewManagerModel.getState());
    }

    /**
     * Switches pages from the test thread, like a presenter on a background
     * thread, then waits until the Swing thread has handled it.
     */
    private void show(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.firePropertyChanged();
        try {
            SwingUtilities.invokeAndWait(() -> { });
        }
        catch (InterruptedException | InvocationTargetException exception) {
            throw new AssertionError(exception);
        }
    }
}
