package com.example.schedule.service;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public final class WindowCalculator {

    private WindowCalculator() {
    }

    /**
     * Принимает номера уроков, которые есть у учителя в один день,
     * и возвращает номера «окон» между первым и последним уроком.
     */
    public static Set<Integer> findWindows(Collection<Integer> lessonNumbers) {
        Set<Integer> windows = new TreeSet<>();
        if (lessonNumbers.isEmpty()) {
            return windows;
        }

        int first = Collections.min(lessonNumbers);
        int last = Collections.max(lessonNumbers);

        for (int number = first + 1; number < last; number++) {
            if (!lessonNumbers.contains(number)) {
                windows.add(number);
            }
        }
        return windows;
    }
}