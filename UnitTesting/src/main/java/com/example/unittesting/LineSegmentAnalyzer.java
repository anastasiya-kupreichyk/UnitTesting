package com.example.unittesting;



public class LineSegmentAnalyzer {

    // Коэффициенты прямой: -3x + 5y - 2 = 0
    private static final int A = -3;
    private static final int B = 5;
    private static final int C = -2;

    private static final double EPSILON = 1e-6;

    /** Проверяет, лежит ли точка на прямой */
    public boolean isPointOnLine(double x, double y) {
        return Math.abs(A * x + B * y + C) < EPSILON;
    }

    /** Значение функции линии для точки */
    public double lineValue(double x, double y) {
        return A * x + B * y + C;
    }

    /** Проверяет, пересекает ли прямая отрезок */
    public boolean doesLineIntersectSegment(double x1, double y1, double x2, double y2) {
        double val1 = lineValue(x1, y1);
        double val2 = lineValue(x2, y2);
        return val1 * val2 <= EPSILON; // учтена погрешность
    }

    /** Находит точку пересечения линии и отрезка */
    public double[] getIntersectionPoint(double x1, double y1, double x2, double y2) {
        if (!doesLineIntersectSegment(x1, y1, x2, y2)) return null;

        double dx = x2 - x1;
        double dy = y2 - y1;

        double denominator = A * dx + B * dy;

        if (Math.abs(denominator) < EPSILON) {
            // Параллельный отрезок
            if (isPointOnLine(x1, y1)) {
                return new double[]{x1, y1}; // отрезок на линии
            }
            return null;
        }

        double t = -(A * x1 + B * y1 + C) / denominator;

        if (t < -EPSILON || t > 1 + EPSILON) return null;

        double x = x1 + t * dx;
        double y = y1 + t * dy;

        return new double[]{x, y};
    }

    /** Проверяет перпендикулярность линии и отрезка */
    public boolean arePerpendicular(double x1, double y1, double x2, double y2) {
        // Вектор линии: (B, -A)
        double segmentDx = x2 - x1;
        double segmentDy = y2 - y1;
        double dot = B * segmentDx + (-A) * segmentDy;
        return Math.abs(dot) < EPSILON;
    }

    /** Проверяет, является ли точка концом отрезка */
    public boolean isEndPoint(double px, double py, double x1, double y1, double x2, double y2) {
        return (Math.abs(px - x1) < EPSILON && Math.abs(py - y1) < EPSILON) ||
                (Math.abs(px - x2) < EPSILON && Math.abs(py - y2) < EPSILON);
    }

    /** Анализ взаимного положения линии и отрезка */
    public String analyzePosition(double x1, double y1, double x2, double y2) {
        if (isPointOnLine(x1, y1) && isPointOnLine(x2, y2)) {
            return "The line segment lies entirely on the straight line.";
        }

        double[] intersection = getIntersectionPoint(x1, y1, x2, y2);

        if (intersection == null) {
            return "The straight line and the line segment do not intersect.";
        }

        StringBuilder result = new StringBuilder();
        result.append(String.format("The straight line and the line segment have ONE common point: (%.2f, %.2f)\n",
                intersection[0], intersection[1]));

        result.append(arePerpendicular(x1, y1, x2, y2) ?
                "The straight line and the line segment are mutually perpendicular.\n" :
                "The straight line and the line segment are NOT mutually perpendicular.\n");

        result.append(isEndPoint(intersection[0], intersection[1], x1, y1, x2, y2) ?
                "The intersection point is an END of the segment." :
                "The intersection point is NOT an end of the segment.");

        return result.toString();
    }
}
