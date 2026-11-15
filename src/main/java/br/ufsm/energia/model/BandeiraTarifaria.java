package br.ufsm.energia.model;

/**
 * Bandeiras tarifárias da ANEEL. Indicam se a geração de energia está mais cara
 * e, por isso, se há um adicional por kWh consumido.
 */
public enum BandeiraTarifaria {
    VERDE,
    AMARELA,
    VERMELHA_PATAMAR_1,
    VERMELHA_PATAMAR_2
}
