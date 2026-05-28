package catan.model.graph;

import catan.model.asset.Pipa;

public class Edge { //ini tuh yang tempat bangun road
    private final Node startNode;
    private final Node endNode;
    private Pipa pipe;

    public Edge(Node startNode, Node endNode) {
        this.startNode = startNode;
        this.endNode = endNode;
    }

    public Node getStartNode() {
        return startNode;
    }

    public Node getEndNode() {
        return endNode;
    }

    public Pipa getPipe() {
        return pipe;
    }

    public boolean hasPipe() {
        // Belum diimplementasikan.
        return false;
    }

    public boolean touches(Node node) {
        // Belum diimplementasikan.
        return false;
    }

    public Node getOppositeNode(Node node) {
        // Belum diimplementasikan.
        return null;
    }

    public void placePipe(Pipa pipe) {
        // Belum diimplementasikan.
    }
}
