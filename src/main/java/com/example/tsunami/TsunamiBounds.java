package com.example.tsunami;

/**
 * Record que armazena os limites da arena da tsunami.
 * Utiliza as coordenadas da WorldBorder para definir a área de atuação.
 * 
 * @param minX Coordenada X mínima (Oeste)
 * @param maxX Coordenada X máxima (Leste)
 * @param minZ Coordenada Z mínima (Sul)
 * @param maxZ Coordenada Z máxima (Norte)
 */
public record TsunamiBounds(double minX, double maxX, double minZ, double maxZ) {
    
    /**
     * Valida se as coordenadas são consistentes
     */
    public TsunamiBounds {
        if (minX >= maxX || minZ >= maxZ) {
            throw new IllegalArgumentException("Limites inválidos: min deve ser menor que max");
        }
    }
    
    /**
     * Retorna a largura da arena (Leste-Oeste)
     */
    public double width() {
        return maxX - minX;
    }
    
    /**
     * Retorna a profundidade da arena (Sul-Norte)
     */
    public double depth() {
        return maxZ - minZ;
    }
}
