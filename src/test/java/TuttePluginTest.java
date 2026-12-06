import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.leti.wise.task.graph.model.Graph;
import ru.leti.wise.task.graph.util.JsonUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TuttePluginTest {

    // Файл | Татта | двойственный | хроматический | потоковый
    // χроматическое число | петли | мосты | деревья | максимальные ост. леса | все ост. леса
    // подграфы с сохранением компонент | ациклические | вполне циклические | все подграфы
    @ParameterizedTest(name = "{index}. {0}")
    @CsvSource(delimiter = '|', value = {
            "butterfly.json | x^4 + 2x^3 + 2x^2y + x^2 + 2xy + y^2"
                    + " | x^2 + 2xy^2 + 2xy + y^4 + 2y^3 + y^2"
                    + " | q^5 - 6q^4 + 13q^3 - 12q^2 + 4q | q^2 - 2q + 1"
                    + " | 3 | false | false | 9 | 9 | 49 | 16 | 36 | 4 | 64",

            "c4.json | x^3 + x^2 + x + y | x + y^3 + y^2 + y"
                    + " | q^4 - 4q^3 + 6q^2 - 3q | q - 1"
                    + " | 2 | false | false | 4 | 4 | 15 | 5 | 14 | 2 | 16",

            "forest(k3+vertex).json | x^2 + x + y | x + y^2 + y"
                    + " | q^4 - 3q^3 + 2q^2 | q - 1"
                    + " | 3 | false | false | 0 | 3 | 7 | 4 | 6 | 2 | 8",

            "k4.json | x^3 + 3x^2 + 4xy + 2x + y^3 + 3y^2 + 2y"
                    + " | x^3 + 3x^2 + 4xy + 2x + y^3 + 3y^2 + 2y"
                    + " | q^4 - 6q^3 + 11q^2 - 6q | q^3 - 6q^2 + 11q - 6"
                    + " | 4 | false | false | 16 | 16 | 38 | 38 | 24 | 24 | 64",

            "multy(2 vertex_3 edges).json | x + y^2 + y | x^2 + x + y"
                    + " | q^2 - q | q^2 - 3q + 2"
                    + " | 2 | false | false | 3 | 3 | 4 | 7 | 2 | 6 | 8",

            "p4.json | x^3 | y^3 | q^4 - 3q^3 + 3q^2 - q | 0"
                    + " | 2 | false | true | 1 | 1 | 8 | 1 | 8 | 0 | 8",

            "selfloop.json | y | x | 0 | q - 1"
                    + " | -1 | true | false | 1 | 1 | 1 | 2 | 0 | 2 | 2"
    })
    void shouldReportAllGraphProperties(
            String fileName,
            String tutte,
            String dual,
            String chromatic,
            String flow,
            int chromaticNumber,
            boolean hasLoops,
            boolean hasBridges,
            int trees,
            int maximalForests,
            int forests,
            int componentPreservingSubgraphs,
            int acyclicOrientations,
            int totallyCyclicOrientations,
            int subgraphs
    ) throws Exception {
        Graph graph = loadGraph(fileName);
        String report = new TuttePlugin().run(graph);
        List<String> lines = report.lines().toList();

        assertAll(fileName,
                () -> assertReportLine(lines, "Многочлен Татта T(x, y): " + tutte),
                () -> assertReportLine(lines, "Многочлен Татта T(y, x): " + dual),
                () -> assertReportLine(lines, "Хроматический многочлен P(q): " + chromatic),
                () -> assertReportLine(lines, "Потоковый многочлен F(q): " + flow),
                () -> assertReportLine(lines, "Хроматическое число: " + chromaticNumber),
                () -> assertReportLine(lines, "Наличие петель: " + hasLoops),
                () -> assertReportLine(lines, "Наличие мостов: " + hasBridges),
                () -> assertReportLine(lines, "Остовные деревья: " + trees),
                () -> assertReportLine(lines, "Максимальные остовные леса T(1, 1): " + maximalForests),
                () -> assertReportLine(lines, "Все остовные леса T(2, 1): " + forests),
                () -> assertReportLine(lines,
                        "Остовные подграфы с сохранением компонент T(1, 2): "
                                + componentPreservingSubgraphs),
                () -> assertReportLine(lines, "Ациклические ориентации T(2, 0): " + acyclicOrientations),
                () -> assertReportLine(lines,
                        "Вполне циклические ориентации T(0, 2): " + totallyCyclicOrientations),
                () -> assertReportLine(lines, "Все остовные подграфы T(2, 2): " + subgraphs)
        );
    }

    private Graph loadGraph(String fileName) throws Exception {
        var resource = getClass().getClassLoader().getResource(fileName);
        if (resource == null) {
            throw new IllegalStateException("Файл " + fileName + " не найден в src/test/resources");
        }

        String json = Files.readString(Path.of(resource.toURI()), StandardCharsets.UTF_8);
        return JsonUtils.deserializeGraph(json);
    }

    private void assertReportLine(List<String> lines, String expected) {
        assertTrue(lines.contains(expected),
                () -> "Ожидалась строка «" + expected + "». Отчёт:\n" + String.join("\n", lines));
    }
}