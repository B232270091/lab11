package mn.edu.must.sqat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade ----

    @ParameterizedTest
    @CsvSource({
            "100, A", "95, A", "90, A",
            "89.99, B", "85, B", "80, B",
            "79.99, C", "75, C", "70, C",
            "69.99, D", "65, D", "60, D",
            "59.99, F", "30, F", "0, F"
    })
    void letterGrade_returnsExactLetter(double score, String expected) {
        assertEquals(expected, calc.letterGrade(score));
    }

    @ParameterizedTest
    @CsvSource({"-1", "-0.01", "100.01", "101"})
    void letterGrade_invalidInputs_throw(double score) {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(score));
    }

    // ---- gpa ----

    // нэг дүнтэй массив: switch-ийн салаа бүрийг тусад нь шалгана
    @ParameterizedTest
    @CsvSource({"95, 4.0", "85, 3.0", "75, 2.0", "65, 1.0", "40, 0.0"})
    void gpa_singleScore(double score, double expected) {
        assertEquals(expected, calc.gpa(new double[]{score}), 1e-9);
    }

    @Test
    void gpa_returnsExactAverage() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9);
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{95, 85, 75, 65, 40}), 1e-9);
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship ----

    @ParameterizedTest(name = "gpa={0}, credits={1}, violation={2} -> {3}")
    @CsvSource({
            // 100%
            "4.0,  20, false, 100",
            "3.8,  15, false, 100",
            // 3.8 / 15-аас нэг нь дутсан
            "3.79, 15, false, 70",
            "3.8,  14, false, 70",
            // 70%
            "3.4,  12, false, 70",
            // 3.4 / 12-оос нэг нь дутсан
            "3.39, 12, false, 50",
            "3.4,  11, false, 50",
            // 50%
            "3.0,   0, false, 50",
            // тэтгэлэггүй
            "2.99, 20, false, 0",
            "0,    20, false, 0",
            // сахилгын зөрчил
            "4.0,  20, true,  0"
    })
    void scholarship_returnsExactPercent(double gpa, int credits, boolean violation, int expected) {
        assertEquals(expected, calc.scholarship(gpa, credits, violation));
    }

    @ParameterizedTest
    @CsvSource({"-0.01, 10", "4.01, 10", "4.1, 10", "3.0, -1"})
    void scholarship_invalidInputs_throw(double gpa, int credits) {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(gpa, credits, false));
    }
}
