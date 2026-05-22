package gui.components;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;
import utils.UITheme;

import java.awt.Color;

public final class AppIcons {
    private AppIcons() {}

    public static FontIcon icon(Ikon icon) {
        return icon(icon, 16, UITheme.TEXT);
    }

    public static FontIcon icon(Ikon icon, int size, Color color) {
        FontIcon fontIcon = FontIcon.of(icon, size);
        fontIcon.setIconColor(color);
        return fontIcon;
    }

    public static FontIcon createIcon(String iconName, int size, Color color) {
        return icon(resolve(iconName), size, color);
    }

    private static Ikon resolve(String iconName) {
        return switch (iconName.toUpperCase()) {
            case "HOSPITAL" -> FontAwesomeSolid.HOSPITAL;
            case "TH_LARGE", "DASHBOARD", "GRID" -> FontAwesomeSolid.TH_LARGE;
            case "CALENDAR_ALT", "CALENDAR" -> FontAwesomeSolid.CALENDAR_ALT;
            case "USERS", "GROUP" -> FontAwesomeSolid.USERS;
            case "USER_MD", "DOCTOR", "USER_MD_PLUS" -> FontAwesomeSolid.USER_MD;
            case "FILE_ALT", "REPORT", "FILE_CHART" -> FontAwesomeSolid.FILE_ALT;
            case "COG", "SETTINGS" -> FontAwesomeSolid.COG;
            case "POWER_OFF", "LOGOUT" -> FontAwesomeSolid.POWER_OFF;
            case "CLOCK" -> FontAwesomeSolid.CLOCK;
            case "MAP_MARKER", "LOCATION" -> FontAwesomeSolid.MAP_MARKER_ALT;
            case "CALENDAR_CHECK" -> FontAwesomeSolid.CALENDAR_CHECK;
            case "USER_PLUS" -> FontAwesomeSolid.USER_PLUS;
            case "CALENDAR_PLUS" -> FontAwesomeSolid.CALENDAR_PLUS;
            case "FILE_MEDICAL" -> FontAwesomeSolid.FILE_MEDICAL;
            case "BARS" -> FontAwesomeSolid.BARS;
            case "SHIELD", "SECURITY" -> FontAwesomeSolid.SHIELD_ALT;
            case "BRUSH", "THEME" -> FontAwesomeSolid.PAINT_BRUSH;
            case "GLOBE", "LANGUAGE" -> FontAwesomeSolid.GLOBE;
            case "DATABASE" -> FontAwesomeSolid.DATABASE;
            case "EMAIL", "ENVELOPE" -> FontAwesomeSolid.ENVELOPE;
            case "HISTORY", "LOGS" -> FontAwesomeSolid.HISTORY;
            case "FOLDER", "FOLDER_OPEN" -> FontAwesomeSolid.FOLDER_OPEN;
            case "UPLOAD", "BACKUP" -> FontAwesomeSolid.CLOUD_UPLOAD_ALT;
            case "DOWNLOAD" -> FontAwesomeSolid.DOWNLOAD;
            case "RESTORE" -> FontAwesomeSolid.UNDO_ALT;
            case "EYE", "VIEW" -> FontAwesomeSolid.EYE;
            case "SAVE" -> FontAwesomeSolid.SAVE;
            case "TIMES", "CLOSE", "CANCEL" -> FontAwesomeSolid.TIMES_CIRCLE;
            case "BELL" -> FontAwesomeSolid.BELL;
            case "WRENCH" -> FontAwesomeSolid.WRENCH;
            case "USER" -> FontAwesomeSolid.USER;
            default -> FontAwesomeSolid.CIRCLE;
        };
    }

    public static FontIcon plus() { return icon(FontAwesomeSolid.PLUS_SQUARE); }
    public static FontIcon edit() { return icon(FontAwesomeSolid.EDIT); }
    public static FontIcon delete() { return icon(FontAwesomeSolid.TRASH); }
    public static FontIcon refresh() { return icon(FontAwesomeSolid.SYNC_ALT); }
    public static FontIcon search() { return icon(FontAwesomeSolid.SEARCH); }
    public static FontIcon users() { return icon(FontAwesomeSolid.USERS); }
    public static FontIcon doctor() { return icon(FontAwesomeSolid.USER_MD); }
    public static FontIcon calendar() { return createIcon("CALENDAR_ALT", 16, UITheme.TEXT); }
    public static FontIcon calendarCheck() { return createIcon("CALENDAR_CHECK", 18, UITheme.TEXT); }
    public static FontIcon clock() { return createIcon("CLOCK", 14, UITheme.TEXT); }
    public static FontIcon dashboard() { return icon(FontAwesomeSolid.TH_LARGE); }
    public static FontIcon report() { return icon(FontAwesomeSolid.FILE_ALT); }
    public static FontIcon settings() { return icon(FontAwesomeSolid.COG); }
    public static FontIcon logout() { return icon(FontAwesomeSolid.POWER_OFF); }
    public static FontIcon bars() { return icon(FontAwesomeSolid.BARS); }
    public static FontIcon hospital() { return createIcon("HOSPITAL", 28, UITheme.TEXT); }
}
