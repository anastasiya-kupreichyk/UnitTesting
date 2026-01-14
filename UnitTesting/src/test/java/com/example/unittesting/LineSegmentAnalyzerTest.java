package com.example.unittesting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LineSegmentAnalyzerTest {

    private LineSegmentAnalyzer analyzer;
    private static final double DELTA = 1e-2;

    @BeforeEach
    void setUp() {
        analyzer = new LineSegmentAnalyzer();
    }

    // ======================================================
    // isPointOnLine
    // ======================================================

    @ParameterizedTest
    @CsvSource({
            "1, 1, true",
            "4, 2.8, true",
            "-1, -0.2, true",
            "0, 0, false",
            "5, 5, false"
    })
    @DisplayName("Проверка: лежит ли точка на прямой")
    void testIsPointOnLine(double x, double y, boolean expected) {
        assertEquals(expected, analyzer.isPointOnLine(x, y));
    }

    // ======================================================
    // doesLineIntersectSegment
    // ======================================================

    @ParameterizedTest
    @MethodSource("provideSegmentsForIntersection")
    @DisplayName("Проверка пересечения прямой и отрезка")
    void testDoesLineIntersectSegment(double x1, double y1, double x2, double y2, boolean expected) {
        assertEquals(expected, analyzer.doesLineIntersectSegment(x1, y1, x2, y2));
    }

    static Stream<Arguments> provideSegmentsForIntersection() {
        return Stream.of(
                Arguments.of(0, 0, 1, 0, false),     // нет пересечения
                Arguments.of(0, 0, 4, 4, true),      // пересекает
                Arguments.of(1, 1, 5, 5, true),      // начало на линии
                Arguments.of(0, 0, 4, 2.8, true),    // конец на линии
                Arguments.of(1, 1, 4, 2.8, true),    // весь на линии
                Arguments.of(0, 0, 0, 0, false),     // вырожденный
                Arguments.of(0, 0, 0, 5, true),      // вертикальный
                Arguments.of(0, 2, 5, 2, true),      // горизонтальный
                Arguments.of(-5, -5, 5, 5, true),    // отрицательные
                Arguments.of(100, 50, 200, 150, true) // большие числа
        );
    }

    // ======================================================
    // getIntersectionPoint
    // ======================================================

    @Test
    @DisplayName("Нет пересечения")
    void testNoIntersectionPoint() {
        assertNull(analyzer.getIntersectionPoint(0, 0, 1, 0));
    }

    @Test
    @DisplayName("Пересечение в середине")
    void testIntersectionInMiddle() {
        double[] p = analyzer.getIntersectionPoint(0, 0, 4, 4);
        assertNotNull(p);
        assertEquals(1.54, p[0], DELTA);
        assertEquals(1.54, p[1], DELTA);
    }

    @Test
    @DisplayName("Вертикальный отрезок")
    void testVerticalSegmentIntersection() {
        double[] p = analyzer.getIntersectionPoint(2, 0, 2, 5);
        assertNotNull(p);
        assertEquals(2, p[0], DELTA);
        assertEquals(1.6, p[1], DELTA);
    }

    @Test
    @DisplayName("Горизонтальный отрезок")
    void testHorizontalSegmentIntersection() {
        double[] p = analyzer.getIntersectionPoint(0, 2, 5, 2);
        assertNotNull(p);
        assertEquals(2.67, p[0], DELTA);
        assertEquals(2, p[1], DELTA);
    }

    @Test
    @DisplayName("Вырожденный отрезок — точка")
    void testDegenerateSegment() {
        double[] p = analyzer.getIntersectionPoint(1, 1, 1, 1);
        assertNotNull(p);
        assertEquals(1, p[0], DELTA);
        assertEquals(1, p[1], DELTA);
    }

    // ======================================================
    // arePerpendicular
    // ======================================================

    @ParameterizedTest
    @CsvSource({
            "2, 1, -1, 6, true",
            "0, 0, 4, 4, false",
            "1, 1, 5, 5, false",
            "0, 0, -3, 5, true"
    })
    @DisplayName("Проверка перпендикулярности")
    void testArePerpendicular(double x1, double y1, double x2, double y2, boolean expected) {
        assertEquals(expected, analyzer.arePerpendicular(x1, y1, x2, y2));
    }

    // ======================================================
    // isEndPoint
    // ======================================================

    @Test
    void testIsEndPoint() {
        assertTrue(analyzer.isEndPoint(1, 1, 1, 1, 5, 5));
        assertTrue(analyzer.isEndPoint(5, 5, 1, 1, 5, 5));
        assertFalse(analyzer.isEndPoint(3, 3, 1, 1, 5, 5));
    }

    // ======================================================
    // analyzePosition
    // ======================================================

    @ParameterizedTest
    @MethodSource("provideSegmentsForAnalysis")
    @DisplayName("Комплексный анализ положения")
    void testAnalyzePosition(double x1, double y1, double x2, double y2, String expectedText) {
        String result = analyzer.analyzePosition(x1, y1, x2, y2);
        assertTrue(result.contains(expectedText),
                "Expected to contain: " + expectedText + "\nBut was:\n" + result);
    }

    static Stream<Arguments> provideSegmentsForAnalysis() {
        return Stream.of(
                Arguments.of(0, 0, 1, 0, "do not intersect"),
                Arguments.of(0, 0, 4, 4, "ONE common point"),
                Arguments.of(1, 1, 5, 5, "END of the segment"),
                Arguments.of(1, 1, 4, 2.8, "lies entirely on"),
                Arguments.of(2, 1, -1, 6, "mutually perpendicular"),
                Arguments.of(0, 0, 0, 0, "ONE common point"),
                Arguments.of(-5, -5, 5, 5, "ONE common point"),
                Arguments.of(100, 50, 200, 150, "ONE common point")
        );
    }
}
