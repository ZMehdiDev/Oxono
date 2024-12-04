package oxono_g62761.model.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Observable interface for implementing the Observer design pattern.
 */
public interface Observable {
    List<Observer> observers = new ArrayList<>();

    /**
     * Registers a new observer.
     *
     * @param observer The observer to add.
     */
    void addObserver(Observer observer);

    /**
     * Removes an observer.
     *
     * @param observer The observer to remove.
     */
    void removeObserver(Observer observer);

    /**
     * Notifies all registered observers about a change.
     */
    void notifyObservers();
}

