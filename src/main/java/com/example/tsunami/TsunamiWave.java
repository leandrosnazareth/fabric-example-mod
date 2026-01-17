package com.example.tsunami;

/**
 * Record imutável que representa o estado atual da onda de tsunami.
 * Utiliza as features do Java 17 para estruturas de dados eficientes.
 * 
 * @param bounds Limites da arena
 * @param currentZ Posição Z atual da frente da onda
 * @param height Altura da onda acima do terreno
 * @param speed Velocidade de avanço (blocos por tick)
 */
public record TsunamiWave(TsunamiBounds bounds, double currentZ, int height, double speed) {
    
    /**
     * Valida os parâmetros da onda
     */
    public TsunamiWave {
        if (height <= 0) {
            throw new IllegalArgumentException("Altura deve ser positiva");
        }
        if (speed <= 0) {
            throw new IllegalArgumentException("Velocidade deve ser positiva");
        }
    }
    
    /**
     * Retorna uma nova onda com posição avançada.
     * Imutabilidade garante thread-safety.
     */
    public TsunamiWave advance() {
        return new TsunamiWave(bounds, currentZ + speed, height, speed);
    }
    
    /**
     * Verifica se a onda está dentro dos limites
     */
    public boolean isWithinBounds() {
        return currentZ >= bounds.minZ() && currentZ <= bounds.maxZ();
    }
    
    /**
     * Retorna o progresso percentual (0.0 a 1.0)
     */
    public double progress() {
        double totalDistance = bounds.maxZ() - bounds.minZ();
        double currentDistance = currentZ - bounds.minZ();
        return Math.min(currentDistance / totalDistance, 1.0);
    }
}
