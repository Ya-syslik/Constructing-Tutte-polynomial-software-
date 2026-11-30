import org.example.Polynomial1D;
import org.example.Polynomial2D;
import org.example.TutteAnalys;
import org.example.TutteCompute;
import org.example.WiseTaskGraphAdapter;
import ru.leti.wise.task.graph.model.Graph;
import ru.leti.wise.task.plugin.graph.GraphCharacteristic;

public class TuttePlugin implements GraphCharacteristic {

    @Override
    public int run(Graph graph) {
        org.example.Graph internalGraph = new WiseTaskGraphAdapter().toInternalGraph(graph);

        int n = internalGraph.getAdjacencyMap().size();
        int m = internalGraph.getEdgeList().size();
        internalGraph.recalculateConnectedComponentCnt();
        int k = internalGraph.getConnectedComponentCnt();

        Polynomial2D tutte = new TutteCompute().compute(internalGraph);
        TutteAnalys analys = new TutteAnalys(tutte, n, m, k);

        //String report = buildReport(analys);
        //System.out.println(report);

        return analys.spanningTreeCount().intValueExact();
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
                // Многочлены от двух и одной переменной.
                "Многочлен Татта T(x, y): " + analys.getTuttePolynomial(),
                "Двойственный многочлен Татта T*(x, y): " + dual,
                "Хроматический многочлен P(q): " + chromatic,
                "Потоковый многочлен F(q): " + flow,

                // Структурные свойства графа (наличие петель, мостов и минимальное число цветов).
                "Хроматическое число: " + chi,
                "Наличие петель: " + analys.hasLoops(),
                "Наличие мостов: " + analys.hasBridges(),

                // Частные значения T(x, y) в ключевых точках
                "Остовные деревья T(1, 1): " + analys.spanningTreeCount(),
                "Максимальные остовные леса T(1, 1): " + analys.maximalSpanningForestCount(),
                "Все остовные леса T(2, 1): " + analys.spanningForestCount(),
                "Остовные подграфы с сохранением компонент T(1, 2): " + analys.componentPreservingSpanningSubgraphCount(),
                "Ациклические ориентации T(2, 0): " + analys.acyclicOrientationCount(),
                "Вполне циклические ориентации T(0, 2): " + analys.totallyCyclicOrientationCount(),
                "Все остовные подграфы T(2, 2): " + analys.spanningSubgraphCount()
        );
    }
}