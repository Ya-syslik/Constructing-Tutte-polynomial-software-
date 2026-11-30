import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.leti.wise.task.graph.model.Graph;
import ru.leti.wise.task.graph.util.JsonUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TuttePluginTest {

    private Graph loadGraph(String resourceName) throws Exception {
        var resource = getClass().getClassLoader().getResource(resourceName);
        if (resource == null) {
            throw new IllegalStateException("Файл " + resourceName + " не найден в src/test/resources");
        }
        String json = Files.readString(Path.of(resource.toURI()), StandardCharsets.UTF_8);
        return JsonUtils.deserializeGraph(json);
    }

    @ParameterizedTest(name = "{0} -> ожидается {1}")
    @CsvSource({
            "butterfly.json, 9",
            "k4.json, 16",
            "c4.json, 4",
            "p4.json, 1",
            "'forest(k3+vertex).json', 3",
            "'multy(2 vertex_3 edges).json', 3"
    })
    void shouldRunTuttePluginOnGraphs(String fileName, int expectedValue) throws Exception {
        Graph graph = loadGraph(fileName);

        TuttePlugin plugin = new TuttePlugin();
        int actual = plugin.run(graph);

        assertEquals(expectedValue, actual);
    }

    @Test
    void shouldRunTuttePluginOnSelfLoop() throws Exception {
        Graph graph = loadGraph("selfloop.json");

        TuttePlugin plugin = new TuttePlugin();
        int actual = plugin.run(graph);

        // Для 1 вершины и 1 петли T(x, y) = y, поэтому T(1, 1) = 1
        assertEquals(1, actual);
    }
}