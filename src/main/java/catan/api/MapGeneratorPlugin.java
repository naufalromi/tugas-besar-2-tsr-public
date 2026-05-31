package catan.api;

import catan.model.graph.Board;

public interface MapGeneratorPlugin {
    Board generateBoard();
}
