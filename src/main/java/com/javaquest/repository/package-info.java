/**
 * Camada de persistência JDBC integrada ao PostgreSQL do Supabase, responsável por aplicar
 * o contexto transacional de Row-Level Security ({@code javaquest.player_id}), invocar comandos
 * PL/pgSQL idempotentes e consultar catálogos 2D e views consolidadas de métricas.
 */
package com.javaquest.repository;
