package com.example.tsunami.commands;

import com.example.tsunami.TsunamiManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/**
 * Comandos de controle da Tsunami.
 * Requer permissão de operador (nível 2).
 */
public class TsunamiCommand {
    
    /**
     * Registra os comandos /tsunami
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("tsunami")
            .requires(source -> source.hasPermission(2)) // Requer OP
            .then(Commands.literal("setup")
                .then(Commands.argument("radius", DoubleArgumentType.doubleArg(50, 10000))
                    .executes(TsunamiCommand::executeSetup)
                )
            )
            .then(Commands.literal("start")
                .executes(TsunamiCommand::executeStart)
            )
            .then(Commands.literal("stop")
                .executes(TsunamiCommand::executeStop)
            )
        );
    }
    
    /**
     * Executa /tsunami setup <raio>
     * Configura a WorldBorder e prepara a arena
     */
    private static int executeSetup(CommandContext<CommandSourceStack> context) {
        double radius = DoubleArgumentType.getDouble(context, "radius");
        ServerLevel world = context.getSource().getLevel();
        
        TsunamiManager.getInstance().setup(world, radius);
        
        context.getSource().sendSuccess(
            () -> Component.literal("§b[Tsunami] §fArena configurada com raio de §e" + radius + " §fblocos!"),
            true
        );
        
        return 1;
    }
    
    /**
     * Executa /tsunami start
     * Inicia o avanço da onda
     */
    private static int executeStart(CommandContext<CommandSourceStack> context) {
        ServerLevel world = context.getSource().getLevel();
        
        if (TsunamiManager.getInstance().isActive()) {
            context.getSource().sendFailure(
                Component.literal("§c[Tsunami] A tsunami já está ativa!")
            );
            return 0;
        }
        
        TsunamiManager.getInstance().start(world);
        
        context.getSource().sendSuccess(
            () -> Component.literal("§b[Tsunami] §fA tsunami foi iniciada! §cCORRAM!"),
            true
        );
        
        return 1;
    }
    
    /**
     * Executa /tsunami stop
     * Para a tsunami imediatamente
     */
    private static int executeStop(CommandContext<CommandSourceStack> context) {
        if (!TsunamiManager.getInstance().isActive()) {
            context.getSource().sendFailure(
                Component.literal("§c[Tsunami] Nenhuma tsunami está ativa!")
            );
            return 0;
        }
        
        TsunamiManager.getInstance().stop();
        
        context.getSource().sendSuccess(
            () -> Component.literal("§b[Tsunami] §fA tsunami foi parada!"),
            true
        );
        
        return 1;
    }
}
