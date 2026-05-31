package catan.model.graph;

import catan.model.value.TerrainType;
import java.util.List;

public abstract class TileDecorator implements TileComponent {
    protected final TileComponent delegate;

    protected TileDecorator(TileComponent delegate) {
        this.delegate = delegate;
    }

    @Override
    public int getCol() { return delegate.getCol(); }

    @Override
    public int getRow() { return delegate.getRow(); }

    @Override
    public TerrainType getType() { return delegate.getType(); }

    @Override
    public int getNumber() { return delegate.getNumber(); }

    @Override
    public boolean getHasNimon() { return delegate.getHasNimon(); }

    @Override
    public List<Node> getCornerNodes() { return delegate.getCornerNodes(); }

    @Override
    public List<Edge> getBorderEdges() { return delegate.getBorderEdges(); }

    @Override
    public boolean producesOn(int diceValue) { return delegate.producesOn(diceValue); }

    @Override
    public boolean canProduceResource() { return delegate.canProduceResource(); }

    @Override
    public void attachCornerNode(Node node) { delegate.attachCornerNode(node); }

    @Override
    public void attachBorderEdge(Edge edge) { delegate.attachBorderEdge(edge); }

    @Override
    public void setHasNimon(boolean status) { delegate.setHasNimon(status); }
}

