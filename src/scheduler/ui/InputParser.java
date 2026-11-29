package scheduler.ui;

public class InputParser {

    /** Reads one whole number between min and max. */
    public static int parseInt(String text, String fieldName, int min, int max) {
        String t = text.trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is empty. Please enter a number.");
        }
        int value;
        try {
            value = Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number (you typed \"" + t + "\").");
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(fieldName + " must be from " + min + " to " + max + ".");
        }
        return value;
    }

    public static int[] parseList(String text, String fieldName, int min, int max) {
        String t = text.trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is empty. Enter numbers separated by spaces.");
        }
        String[] parts = t.split("[,\\s]+");
        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                values[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(fieldName + ": \"" + parts[i] + "\" is not a whole number.");
            }
            if (values[i] < min || values[i] > max) {
                throw new IllegalArgumentException(fieldName + ": value " + values[i]
                        + " (item " + (i + 1) + ") must be from " + min + " to " + max + ".");
            }
        }
        return values;
    }
}
