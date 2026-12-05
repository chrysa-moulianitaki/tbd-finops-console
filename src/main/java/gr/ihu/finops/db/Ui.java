package gr.ihu.finops.db;

public final class Ui {
    private Ui() { }

    public static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) t = t.getCause();
        String m = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
        int where = m.indexOf("\n  Where:");
        if (where > 0) m = m.substring(0, where);
        return m.replaceFirst("^ERROR: ", "");
    }
}
