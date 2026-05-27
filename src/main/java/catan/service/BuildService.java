package catan.service;

import catan.api.GameState;
import catan.api.Player;
import catan.model.asset.Laboratorium;
import catan.model.asset.Pipa;
import catan.model.asset.PosPantau;
import catan.model.graph.Edge;
import catan.model.graph.Node;

public interface BuildService {
    Pipa buildPipe(GameState state, Player player, Edge edge);
    PosPantau buildWatchPost(GameState state, Player player, Node node);
    Laboratorium upgradeToLaboratory(GameState state, Player player, Node node);
}
