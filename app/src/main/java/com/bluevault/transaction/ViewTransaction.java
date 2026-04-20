package com.bluevault.transaction;

public class ViewTransaction {

    public void display(String[] history, int count, boolean hasAccount) {
        System.out.println(render(history, count, hasAccount));
    }

    public String render(String[] history, int count, boolean hasAccount) {
        StringBuilder builder = new StringBuilder();
        builder.append("===== TRANSACTION HISTORY =====\n");

        if (!hasAccount) {
            builder.append("Error: No account found.\n");
        } else if (count == 0) {
            builder.append("No transactions found for this account.\n");
        } else {
            for (int index = 0; index < count && index < history.length; index++) {
                builder.append('[')
                    .append(index + 1)
                    .append("] ")
                    .append(history[index])
                    .append('\n');
            }
        }

        builder.append("===============================");
        return builder.toString();
    }
}
