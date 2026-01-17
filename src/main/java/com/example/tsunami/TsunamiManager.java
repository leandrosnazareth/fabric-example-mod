package com.example.tsunami;

import java.util.ArrayList;
import java.util.List;

import com.example.ExampleMod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;

/**
 * Gerenciador principal da Tsunami.
 * Implementa processamento em fatias para otimização de performance.
 */
public class TsunamiManager {
    private static final TsunamiManager INSTANCE = new TsunamiManager();
    
    // Configurações de performance
    private static final int BLOCKS_PER_TICK = 500; // Blocos processados por tick
    private static final int WAVE_HEIGHT = 15; // Altura da onda acima do terreno
    private static final double WAVE_SPEED = 0.5; // Blocos por tick
    
    private boolean active = false;
    private TsunamiWave currentWave = null;
    private ServerBossEvent bossBar;
    
    private TsunamiManager() {
        this.bossBar = new ServerBossEvent(
            Component.literal("Tsunami Approaching"),
            BossEvent.BossBarColor.BLUE,
            BossEvent.BossBarOverlay.PROGRESS
        );
    }
    
    public static TsunamiManager getInstance() {
        return INSTANCE;
    }
    
    /**
     * Configura a arena com WorldBorder
     */
    public void setup(ServerLevel world, double radius) {
        WorldBorder border = world.getWorldBorder();
        Vec3 center = Vec3.ZERO;
        
        border.setCenter(center.x, center.z);
        border.setSize(radius * 2);
        border.setWarningDistance(50);
        
        ExampleMod.LOGGER.info("Arena configurada com raio: {} blocos", radius);
    }
    
    /**
     * Inicia a tsunami
     */
    public void start(ServerLevel world) {
        if (active) {
            ExampleMod.LOGGER.warn("Tsunami já está ativa!");
            return;
        }
        
        WorldBorder border = world.getWorldBorder();
        
        // Calcula os limites da tsunami baseado na WorldBorder
        TsunamiBounds bounds = calculateBounds(border);
        
        // Cria a onda inicial
        this.currentWave = new TsunamiWave(
            bounds,
            bounds.minZ(), // Começa no limite sul
            WAVE_HEIGHT,
            WAVE_SPEED
        );
        
        this.active = true;
        
        // Adiciona todos os jogadores à BossBar
        for (ServerPlayer player : world.players()) {
            bossBar.addPlayer(player);
        }
        
        ExampleMod.LOGGER.info("Tsunami iniciada! Limites: {}", bounds);
    }
    
    /**
     * Para a tsunami
     */
    public void stop() {
        this.active = false;
        this.currentWave = null;
        this.bossBar.removeAllPlayers();
        ExampleMod.LOGGER.info("Tsunami parada!");
    }
    
    /**
     * Atualização por tick (otimizada)
     */
    public void tick(MinecraftServer server) {
        if (!active || currentWave == null) {
            return;
        }
        
        ServerLevel overworld = server.overworld();
        
        // Atualiza a posição da onda
        currentWave = currentWave.advance();
        
        // Verifica se a onda chegou ao fim
        if (currentWave.currentZ() >= currentWave.bounds().maxZ()) {
            ExampleMod.LOGGER.info("Tsunami completou o percurso!");
            stop();
            return;
        }
        
        // Processa uma fatia de blocos (otimização)
        processWaveSlice(overworld, currentWave);
        
        // Atualiza a BossBar
        updateBossBar();
    }
    
    /**
     * Processa uma fatia da onda (limitado por BLOCKS_PER_TICK)
     */
    private void processWaveSlice(ServerLevel world, TsunamiWave wave) {
        TsunamiBounds bounds = wave.bounds();
        int blocksProcessed = 0;
        int currentZ = (int) wave.currentZ();
        
        // Lista de posições a processar neste tick
        List<BlockPos> positions = new ArrayList<>();
        
        // Itera apenas na linha atual da tsunami
        for (int x = (int) bounds.minX(); x <= bounds.maxX() && blocksProcessed < BLOCKS_PER_TICK; x++) {
            // Verifica se o chunk está carregado (otimização crítica)
            ChunkPos chunkPos = new ChunkPos(x >> 4, currentZ >> 4);
            if (!world.hasChunk(chunkPos.x, chunkPos.z)) {
                continue; // Pula chunks não carregados
            }
            
            // Encontra a altura do terreno
            BlockPos topPos = world.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, new BlockPos(x, 0, currentZ));
            int groundLevel = topPos.getY();
            
            // Preenche água desde o chão até groundLevel + WAVE_HEIGHT
            for (int y = world.getMinBuildHeight(); y <= groundLevel + wave.height(); y++) {
                BlockPos waterPos = new BlockPos(x, y, currentZ);
                positions.add(waterPos);
                blocksProcessed++;
                
                if (blocksProcessed >= BLOCKS_PER_TICK) {
                    break;
                }
            }
        }
        
        // Coloca os blocos de água (batch)
        for (BlockPos pos : positions) {
            if (world.getBlockState(pos).isAir() || world.getBlockState(pos).canBeReplaced()) {
                world.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
            }
        }
        
        ExampleMod.LOGGER.debug("Processados {} blocos na posição Z={}", blocksProcessed, currentZ);
    }
    
    /**
     * Atualiza a BossBar com a distância restante
     */
    private void updateBossBar() {
        if (currentWave == null) return;
        
        double totalDistance = currentWave.bounds().maxZ() - currentWave.bounds().minZ();
        double currentDistance = currentWave.currentZ() - currentWave.bounds().minZ();
        float progress = (float) Math.min(currentDistance / totalDistance, 1.0);
        
        bossBar.setProgress(progress);
        
        int remainingBlocks = (int) (currentWave.bounds().maxZ() - currentWave.currentZ());
        bossBar.setName(Component.literal("Tsunami: " + remainingBlocks + " blocos restantes"));
    }
    
    /**
     * Calcula os limites da tsunami baseado na WorldBorder
     */
    private TsunamiBounds calculateBounds(WorldBorder border) {
        double centerX = border.getCenterX();
        double centerZ = border.getCenterZ();
        double size = border.getSize() / 2.0;
        
        return new TsunamiBounds(
            centerX - size, // minX (Oeste)
            centerX + size, // maxX (Leste)
            centerZ - size, // minZ (Sul)
            centerZ + size  // maxZ (Norte)
        );
    }
    
    public boolean isActive() {
        return active;
    }
}
