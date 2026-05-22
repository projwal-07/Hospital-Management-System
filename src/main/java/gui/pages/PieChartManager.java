package gui.pages;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;
import utils.UITheme;

import java.awt.Color;
import java.util.Map;

public class PieChartManager {
    public JFreeChart createDepartmentChart(Map<String, Integer> departments) {
        DefaultPieDataset<String> data = new DefaultPieDataset<>();
        departments.forEach((department, count) -> {
            if (count > 0) {
                data.setValue(department, count);
            }
        });

        JFreeChart chart = ChartFactory.createPieChart(null, data, false, false, false);
        chart.setBackgroundPaint(UITheme.CARD);
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(UITheme.CARD);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setLabelGenerator(null);
        plot.setInteriorGap(0.04);
        plot.setSectionPaint("Cardiology", new Color(0x4A, 0x90, 0xE2));
        plot.setSectionPaint("Neurology", new Color(0xF1, 0xC4, 0x0F));
        plot.setSectionPaint("Orthopedics", new Color(0x6A, 0xB0, 0x4A));
        plot.setSectionPaint("Pediatrics", new Color(0xE0, 0x56, 0xFD));
        plot.setSectionPaint("Others", new Color(0x9B, 0x59, 0xB6));
        return chart;
    }

    public Color colorFor(String department) {
        return switch (department) {
            case "Cardiology" -> new Color(0x4A, 0x90, 0xE2);
            case "Neurology" -> new Color(0xF1, 0xC4, 0x0F);
            case "Orthopedics" -> new Color(0x6A, 0xB0, 0x4A);
            case "Pediatrics" -> new Color(0xE0, 0x56, 0xFD);
            default -> new Color(0x9B, 0x59, 0xB6);
        };
    }
}
