package org.example;

import ru.leti.wise.task.graph.model.Graph;
import ru.leti.wise.task.graph.model.Vertex;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WiseTaskGraphAdapter {

    public org.example.Graph toInternalGraph(Graph wiseGraph){
        if (wiseGraph==null){
            throw new IllegalArgumentException("Входной граф должен быть ненулевой");
        }
        if (wiseGraph.isDirect()){
            throw new IllegalArgumentException("Входной граф должен быть неориенттированным");
        }

        List<Edge> edgeList =new ArrayList<>();
        Map<Integer,List<Edge>> adjacencyMap=new HashMap<>();

        if (wiseGraph.getVertexList()!=null){
            for (Vertex vertex:wiseGraph.getVertexList()){
                adjacencyMap.put(vertex.getId(),new ArrayList<>());
            }
        }

        if (wiseGraph.getEdgeList()!=null){
            for (ru.leti.wise.task.graph.model.Edge edge:wiseGraph.getEdgeList()){
                int u=edge.getSource();
                int v=edge.getTarget();

                org.example.Edge internalEdge=new  org.example.Edge(u,v);
                edgeList.add(internalEdge);

                adjacencyMap.computeIfAbsent(u, k -> new ArrayList<>()).add(internalEdge);
                if (u != v) {
                    adjacencyMap.computeIfAbsent(v, k -> new ArrayList<>()).add(internalEdge);
                }

            }
        }
        return new org.example.Graph(edgeList,adjacencyMap);
    }
}
