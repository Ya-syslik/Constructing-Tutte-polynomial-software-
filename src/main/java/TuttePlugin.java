import org.example.Polynomial1D;
import org.example.Polynomial2D;
import org.example.TutteAnalys;
import org.example.TutteCompute;
import org.example.WiseTaskGraphAdapter;
import ru.leti.wise.task.graph.model.Graph;
import ru.leti.wise.task.plugin.graph.GraphInterpretation;

public class TuttePlugin implements GraphInterpretation {

    @Override
    public String run(Graph graph) {
        org.example.Graph internalGraph = new WiseTaskGraphAdapter().toInternalGraph(graph);

        int n = internalGraph.getAdjacencyMap().size();
        int m = internalGraph.getEdgeList().size();
        int k = internalGraph.calculateConnectedComponentCnt();

        Polynomial2D tutte = new TutteCompute().compute(internalGraph);
        TutteAnalys analys = new TutteAnalys(tutte, n, m, k);

        String report = buildReport(analys);

        return report;
    }

    // Собирает единый текстовый отчёт со всеми вычисленными многочленами, свойствами и числовыми характеристиками графа.
    public String buildReport(TutteAnalys analys) {
        // Вычисляем производные многочлены и хроматическое число.
        Polynomial1D chromatic = analys.chromaticPolynomial();
        Polynomial1D flow = analys.flowPolynomial();
        Polynomial2D dual = analys.dualTuttePolynomial();
        int chi = analys.chromaticNumber();

        // Объединяем все показатели в многострочный текст
        return String.join("\n",
                // Многочлены от двух и одной переменной
                "Многочлен Татта T(x, y): " + analys.getTuttePolynomial(),
                // Для плоского графа G - многочлен Татта его двойственного графа
                "Многочлен Татта T(y, x): " + dual,
                "Хроматический многочлен P(q): " + chromatic,
                "Потоковый многочлен F(q): " + flow,

                // Структурные свойства графа (наличие петель, мостов и минимальное число цветов)
                "Хроматическое число: " + chi,
                "Наличие петель: " + analys.hasLoops(),
                "Наличие мостов: " + analys.hasBridges(),

                // У связного графа число остовных деревьев равно T(1, 1)
                // У несвязного графа общего остовного дерева нет, поэтому выводим 0
                "Остовные деревья: " + analys.spanningTreeCount(),

                // По одному остовному дереву в каждой компоненте связности
                "Максимальные остовные леса T(1, 1): " + analys.maximalSpanningForestCount(),

                // Оставляем все вершины и выбираем любой набор рёбер без циклов
                "Все остовные леса T(2, 1): " + analys.spanningForestCount(),

                // Оставляем все вершины
                // Убираем рёбра так, чтобы ни одна компонента связности не распалась
                "Остовные подграфы с сохранением компонент T(1, 2): "
                        + analys.componentPreservingSpanningSubgraphCount(),

                // Направляем рёбра так, чтобы не было направленных циклов
                "Ациклические ориентации T(2, 0): " + analys.acyclicOrientationCount(),

                // Каждое ребро лежит на направленном цикле
                "Вполне циклические ориентации T(0, 2): " + analys.totallyCyclicOrientationCount(),

                // Оставляем все вершины и выбираем любые рёбра
                // Можно не брать ни одного ребра
                "Все остовные подграфы T(2, 2): " + analys.spanningSubgraphCount()
        );
    }
}