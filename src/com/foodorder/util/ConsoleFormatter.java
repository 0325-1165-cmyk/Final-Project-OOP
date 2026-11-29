package com.foodorder.util;

import java.util.List;

/**
 * =========================================================================
 * ADVANCED TERMINAL UI FORMATTING ENGINE
 * Provides ASCII art branding, card panels, grid tables, status steppers,
 * progress bars, and high-contrast colorized components.
 * =========================================================================
 */
public class ConsoleFormatter {

    // ANSI Text Colors
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String DIM     = "\u001B[2m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String PURPLE  = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";

    // ANSI Background Colors
    public static final String BG_BLUE   = "\u001B[44m";
    public static final String BG_GREEN  = "\u001B[42m";
    public static final String BG_YELLOW = "\u001B[43m";
    public static final String BG_CYAN   = "\u001B[46m";
    public static final String BG_DARK   = "\u001B[100m";

    private static boolean useColor = true;

    public static void setUseColor(boolean enabled) {
        useColor = enabled;
    }

    public static String color(String text, String ansiCode) {
        if (!useColor) return text;
        return ansiCode + text + RESET;
    }

    /**
     * Clears terminal console cleanly across Windows and Unix platforms.
     */
    public static void clearScreen() {
        try {
            if (System.console() != null && System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        }
    }

    // -------------------------------------------------------------------------
    // Brand Banner & ASCII Logo
    // -------------------------------------------------------------------------

    public static void printBrandLogo() {
        System.out.println(color("  ╔═══════════════════════════════════════════════════════════════════════════════╗", CYAN));
        System.out.println(color("  ║   ███████╗ ██████╗  ██████╗ ██████╗     ██████╗ ███████╗██████╗ ███████╗      ║", BOLD + YELLOW));
        System.out.println(color("  ║   ██╔════╝██╔═══██╗██╔═══██╗██╔══██╗    ██╔══██╗██╔════╝██╔══██╗██╔════╝      ║", BOLD + YELLOW));
        System.out.println(color("  ║   █████╗  ██║   ██║██║   ██║██║  ██║    ██████╔╝█████╗  ██████╔╝███████╗      ║", BOLD + YELLOW));
        System.out.println(color("  ║   ██╔══╝  ██║   ██║██║   ██║██║  ██║    ██╔═══╝ ██╔══╝  ██╔══██╗╚════██║      ║", BOLD + YELLOW));
        System.out.println(color("  ║   ██║     ╚██████╔╝╚██████╔╝██████╔╝    ██║     ███████╗██║  ██║███████║      ║", BOLD + YELLOW));
        System.out.println(color("  ║   ╚═╝      ╚═════╝  ╚═════╝ ╚═════╝     ╚═╝     ╚══════╝╚═╝  ╚═╝╚══════╝      ║", BOLD + YELLOW));
        System.out.println(color("  ║            LAGUNA STATE POLYTECHNIC UNIVERSITY - OOP FINAL PROJECT            ║", WHITE));
        System.out.println(color("  ║            Food Ordering Management System (Scenario 4 / Pure CLI)            ║", CYAN));
        System.out.println(color("  ╚═══════════════════════════════════════════════════════════════════════════════╝", CYAN));
    }

    public static void printBanner(String title) {
        int width = 75;
        String line = "═".repeat(width);
        System.out.println(color("  ╔" + line + "╗", CYAN));
        int pad = (width - title.length() - 2) / 2;
        String leftPad = " ".repeat(Math.max(0, pad));
        String rightPad = " ".repeat(Math.max(0, width - title.length() - leftPad.length()));
        System.out.println(color("  ║" + leftPad + title.toUpperCase() + rightPad + "║", BOLD + YELLOW));
        System.out.println(color("  ╚" + line + "╝", CYAN));
    }

    public static void printSectionHeader(String sectionTitle) {
        System.out.println();
        System.out.println(color("  ─── [ " + sectionTitle + " ] " + "─".repeat(Math.max(2, 65 - sectionTitle.length())), BOLD + GREEN));
    }

    public static void printDivider() {
        System.out.println(color("  " + "─".repeat(77), DIM + WHITE));
    }

    public static void printDoubleDivider() {
        System.out.println(color("  " + "═".repeat(77), CYAN));
    }

    // -------------------------------------------------------------------------
    // Visual Cards & Panels
    // -------------------------------------------------------------------------

    public static void printCard(String title, String... lines) {
        int width = 75;
        String topBorder = "┌─[ " + title + " ]" + "─".repeat(Math.max(0, width - title.length() - 5)) + "┐";
        System.out.println(color("  " + topBorder, BOLD + CYAN));

        for (String line : lines) {
            String clean = (line != null) ? line : "";
            if (clean.length() > width - 2) {
                clean = clean.substring(0, width - 5) + "...";
            }
            String pad = " ".repeat(Math.max(0, width - clean.length() - 1));
            System.out.println(color("  │ ", CYAN) + clean + color(pad + "│", CYAN));
        }

        System.out.println(color("  └" + "─".repeat(width) + "┘", BOLD + CYAN));
    }

    public static void printUserBadge(String name, String role, int points, String discountLabel) {
        int width = 75;
        System.out.println(color("  ┌" + "─".repeat(width) + "┐", BOLD + BLUE));
        String line1 = String.format("ACTIVE USER : %-22s │ ROLE: %-26s", truncate(name, 22), truncate(role, 26));
        String line2 = String.format("LOYALTY PTS : %-4d pts [REWARDS]     │ PERK: %-26s", points, truncate(discountLabel, 26));
        printCardRow(line1, width);
        printCardRow(line2, width);
        System.out.println(color("  └" + "─".repeat(width) + "┘", BOLD + BLUE));
    }

    private static void printCardRow(String content, int width) {
        int cleanLen = content.replaceAll("\u001B\\[[;\\d]*m", "").length();
        int pad = Math.max(0, width - cleanLen - 1);
        System.out.println(color("  │ ", BLUE) + color(content, WHITE) + " ".repeat(pad) + color("│", BLUE));
    }

    // -------------------------------------------------------------------------
    // Receipt & Invoice Card
    // -------------------------------------------------------------------------

    public static void printReceiptSlip(com.foodorder.model.order.Order order, com.foodorder.model.payment.Payment payment) {
        int width = 75;
        String line = "═".repeat(width);
        String sLine = "─".repeat(width);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        System.out.println(color("  ╔" + line + "╗", CYAN));
        printReceiptCentered("OFFICIAL RESTAURANT INVOICE & RECEIPT", width, BOLD + YELLOW);
        printReceiptCentered("Laguna State Polytechnic University - Food Ordering System", width, WHITE);
        System.out.println(color("  ╠" + line + "╣", CYAN));

        printReceiptRow(String.format("Order Reference : %-22s │ Order Type   : %-22s",
                order.getId(), order.getOrderType().getLabel()), width);
        printReceiptRow(String.format("Date & Time     : %-22s │ Status       : %-22s",
                sdf.format(order.getCreatedAt()), order.getStatus().getDisplay()), width);
        printReceiptRow(String.format("Customer Name   : %-22s │ Customer Type: %-22s",
                truncate(order.getCustomer().getName(), 22), truncate(order.getCustomer().getCustomerType().getDescription(), 22)), width);
        printReceiptRow(String.format("Fulfillment     : %-59s",
                truncate(order.getFulfillmentDetails(), 59)), width);

        System.out.println(color("  ╠" + line + "╣", CYAN));
        printReceiptRow(String.format("%-26s %-5s %-11s %-11s %-12s", "ITEM NAME", "QTY", "UNIT PRICE", "SUBTOTAL", "NOTES"), width);
        System.out.println(color("  ╟" + sLine + "╢", CYAN));

        for (com.foodorder.model.order.OrderItem oi : order.getItems()) {
            printReceiptRow(String.format("%-26s %-5d ₱%-10.2f ₱%-10.2f %-12s",
                    truncate(oi.getItem().getName(), 25),
                    oi.getQuantity(),
                    oi.getItem().calculatePrice(),
                    oi.getSubtotal(),
                    truncate(oi.getSpecialInstructions().isEmpty() ? "-" : oi.getSpecialInstructions(), 12)), width);
        }

        System.out.println(color("  ╠" + line + "╣", CYAN));
        printReceiptRow(String.format("%-48s : ₱%,12.2f", "Gross Items Subtotal", order.calculateSubtotal()), width);
        if (order.calculateDiscountAmount() > 0) {
            printReceiptRow(String.format("%-48s :-₱%,12.2f (%s)",
                    "Discount Deduction", order.calculateDiscountAmount(), truncate(order.getDiscount().getDiscountName(), 15)), width);
        }
        printReceiptRow(String.format("%-48s : ₱%,12.2f", "Net Taxable Amount", order.calculateNetSubtotal()), width);
        printReceiptRow(String.format("%-48s : ₱%,12.2f", String.format("Value Added Tax (%.0f%% VAT)", order.getVatRate() * 100), order.calculateVatAmount()), width);
        if (order.calculateServiceFees() > 0) {
            printReceiptRow(String.format("%-48s : ₱%,12.2f", "Fulfillment / Delivery Surcharge", order.calculateServiceFees()), width);
        }

        System.out.println(color("  ╠" + line + "╣", CYAN));
        printReceiptRow(String.format(color("%-48s : ₱%,12.2f", BOLD + GREEN), "FINAL GRAND TOTAL DUE", order.getPayableAmount()), width);

        if (payment != null) {
            System.out.println(color("  ╠" + line + "╣", CYAN));
            printReceiptRow(String.format("Payment Mode    : %-22s │ Transaction  : %-22s",
                    payment.getPaymentMethodName(), payment.getStatus().getDisplay()), width);
            printReceiptRow(String.format("Payment Ref ID  : %-22s │ Details      : %-22s",
                    payment.getPaymentId(), truncate(payment.getPaymentReceiptDetails(), 22)), width);
        }
        System.out.println(color("  ╚" + line + "╝", CYAN));
    }

    private static void printReceiptCentered(String text, int width, String ansi) {
        int pad = (width - text.length()) / 2;
        String leftPad = " ".repeat(Math.max(0, pad));
        String rightPad = " ".repeat(Math.max(0, width - text.length() - leftPad.length()));
        System.out.println(color("  ║", CYAN) + color(leftPad + text + rightPad, ansi) + color("║", CYAN));
    }

    private static void printReceiptRow(String content, int width) {
        int cleanLen = content.replaceAll("\u001B\\[[;\\d]*m", "").length();
        int pad = Math.max(0, width - cleanLen - 1);
        System.out.println(color("  ║ ", CYAN) + content + " ".repeat(pad) + color("║", CYAN));
    }

    // -------------------------------------------------------------------------
    // Status Stepper & Progress Visualization
    // -------------------------------------------------------------------------

    public static void printStatusStepper(String activeStatus) {
        String s = activeStatus != null ? activeStatus.toUpperCase() : "PENDING";

        String p1 = s.contains("PENDING") ? color("[● PENDING]", BOLD + YELLOW) : color("[○ PENDING]", DIM + WHITE);
        String p2 = s.contains("PREPARING") ? color("[● PREPARING]", BOLD + CYAN) : color("[○ PREPARING]", DIM + WHITE);
        String p3 = (s.contains("READY") || s.contains("DELIVERY")) ? color("[● READY/DISPATCHED]", BOLD + PURPLE) : color("[○ READY/DISPATCHED]", DIM + WHITE);
        String p4 = s.contains("COMPLETED") ? color("[● COMPLETED]", BOLD + GREEN) : color("[○ COMPLETED]", DIM + WHITE);

        System.out.println();
        System.out.println("  LIFECYCLE PIPELINE:");
        System.out.println("  " + p1 + " ──► " + p2 + " ──► " + p3 + " ──► " + p4);
        System.out.println();
    }

    public static void simulateProgress(String message) {
        System.out.print("\n  " + color("[WAIT] ", YELLOW) + message + " ");
        try {
            for (int i = 0; i < 5; i++) {
                System.out.print(color("█", GREEN));
                Thread.sleep(70);
            }
            System.out.println(color(" [DONE]", BOLD + GREEN));
        } catch (InterruptedException ignored) {}
    }

    // -------------------------------------------------------------------------
    // Clean Grid Table Renderer
    // -------------------------------------------------------------------------

    public static void printTable(String[] headers, List<String[]> rows, int[] widths) {
        StringBuilder top = new StringBuilder("  ┌");
        StringBuilder mid = new StringBuilder("  ├");
        StringBuilder bot = new StringBuilder("  └");

        for (int i = 0; i < widths.length; i++) {
            top.append("─".repeat(widths[i]));
            mid.append("─".repeat(widths[i]));
            bot.append("─".repeat(widths[i]));
            if (i < widths.length - 1) {
                top.append("┬");
                mid.append("┼");
                bot.append("┴");
            }
        }
        top.append("┐");
        mid.append("┤");
        bot.append("┘");

        // Top Border
        System.out.println(color(top.toString(), CYAN));

        // Header Row
        StringBuilder hRow = new StringBuilder("  │");
        for (int i = 0; i < headers.length; i++) {
            hRow.append(String.format(" %-" + (widths[i] - 1) + "s│", truncate(headers[i], widths[i] - 2)));
        }
        System.out.println(color(hRow.toString(), BOLD + YELLOW));
        System.out.println(color(mid.toString(), CYAN));

        // Data Rows
        if (rows == null || rows.isEmpty()) {
            int totalW = 0;
            for (int w : widths) totalW += w;
            totalW += widths.length - 1;
            String empty = "No records found.";
            int pad = (totalW - empty.length() - 2) / 2;
            System.out.println(color("  │" + " ".repeat(pad) + empty + " ".repeat(totalW - empty.length() - pad) + "│", DIM + WHITE));
        } else {
            for (String[] r : rows) {
                StringBuilder rowStr = new StringBuilder("  │");
                for (int i = 0; i < widths.length; i++) {
                    String val = (i < r.length && r[i] != null) ? r[i] : "";
                    rowStr.append(String.format(" %-" + (widths[i] - 1) + "s│", truncate(val, widths[i] - 2)));
                }
                System.out.println(rowStr.toString());
            }
        }

        // Bottom Border
        System.out.println(color(bot.toString(), CYAN));
    }

    // -------------------------------------------------------------------------
    // Status Badges & Alerts
    // -------------------------------------------------------------------------

    public static void printSuccess(String message) {
        System.out.println(color("  [✔ SUCCESS] ", BOLD + GREEN) + message);
    }

    public static void printInfo(String message) {
        System.out.println(color("  [ℹ INFO]    ", BOLD + CYAN) + message);
    }

    public static void printWarning(String message) {
        System.out.println(color("  [▲ WARNING] ", BOLD + YELLOW) + message);
    }

    public static void printError(String message) {
        System.out.println(color("  [✖ ERROR]   ", BOLD + RED) + message);
    }

    public static String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, Math.max(0, max - 3)) + "...";
    }
}
