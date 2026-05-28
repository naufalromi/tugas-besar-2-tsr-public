package catan.model.graph;

import catan.model.asset.Pipa;

public class Edge {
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
        return pipe != null;
    }

    public boolean touches(Node node) {
        return startNode.equals(node) || endNode.equals(node);
    }

    public Node getOppositeNode(Node node) {
        if (node.equals(startNode)) return endNode;
        if (node.equals(endNode)) return startNode;
        throw new IllegalArgumentException("Node yang diminta bukan bagian dari Edge ini.");
    }

    public void placePipe(Pipa pipe) {
        if (this.pipe != null) {
            throw new IllegalStateException("Sudah ada pipa yang dibangun di jalur ini!");
        }
        this.pipe = pipe;
    }
}