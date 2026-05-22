package app;

import gui.LoginFrame;
import service.HospitalContext;
import tbi.ConsoleMenu;
import utils.UITheme;

import javax.swing.SwingUtilities;
import java.util.Scanner;

/**
 * Shows the startup mode menu and launches either Swing GUI mode or text-based mode.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class ModeSelection {
    /**
     * Starts the mode selection loop.
     */
    public static void start() {
        HospitalContext context = new HospitalContext();
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("---------------------------------");
            System.out.println("Choose Mode:");
            System.out.println("1. GUI Mode");
            System.out.println("2. Text-Based Mode");
            System.out.println("3. Exit");
            System.out.println("---------------------------------");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine();
            if ("1".equals(choice)) {
                SwingUtilities.invokeLater(() -> {
                    UITheme.install();
                    new LoginFrame(context).setVisible(true);
                });
                return;
            }
            if ("2".equals(choice)) {
                new ConsoleMenu(context, scanner).start();
            } else if ("3".equals(choice)) {
                return;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}
