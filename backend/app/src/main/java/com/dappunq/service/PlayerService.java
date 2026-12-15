package com.dappunq.service;

import com.dappunq.dto.PlayerResponse;
import com.dappunq.model.catalogo.FiltrosCatalogo;
import com.dappunq.model.catalogo.PaginaCatalogo;

import java.util.List;

public interface PlayerService {

    List<PlayerResponse> getAll();

    PlayerResponse findPlayer(Long id);

    PaginaCatalogo consultar(FiltrosCatalogo filtros);
}
