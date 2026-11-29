package com.foodorder;

import com.foodorder.ui.TerminalUI;

/**
 * =========================================================================
 * LSPU FINAL PROJECT IN OBJECT-ORIENTED PROGRAMMING
 * SCENARIO 4: FOOD ORDERING MANAGEMENT SYSTEM
 *
 * System Entry Point.
 * =========================================================================
 */
public class Main {

    public static void main(String[] args) {
        try {
            TerminalUI app = new TerminalUI();
            app.start();
        } catch (Exception e) {
            System.err.println("\n[!] An unhandled fatal exception occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
