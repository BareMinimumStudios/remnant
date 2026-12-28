package net.bms.remnant

import net.bms.remnant.cache.LedgerCache
import net.bms.remnant.command.RemnantCommands
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.fml.common.Mod

@Mod(Remnant.MOD_ID)
object RemnantForgeEntrypoint {
    init {
        Remnant.init()

        // Register common server events on both dedicated and integrated servers.
        // Physical-side gating (Dist.CLIENT/DEDICATED_SERVER) is incorrect for these
        // logical-server events because single-player runs on the client distribution.
        val bus = MinecraftForge.EVENT_BUS
        bus.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedInEvent::class.java, ::onPlayerConnect)
        bus.addListener(EventPriority.NORMAL, false, PlayerEvent.PlayerLoggedOutEvent::class.java, ::onPlayerDisconnect)
        bus.addListener(EventPriority.NORMAL, false, RegisterCommandsEvent::class.java, ::registerCommands)
    }

    private fun onPlayerConnect(event: PlayerEvent.PlayerLoggedInEvent) {
        val server = event.entity.server ?: return
        LedgerCache.getOrCreate(server).uncache(event.entity)
    }

    private fun onPlayerDisconnect(event: PlayerEvent.PlayerLoggedOutEvent) {
        val server = event.entity.server ?: return
        LedgerCache.getOrCreate(server).cache(event.entity)
    }

    private fun registerCommands(event: RegisterCommandsEvent) {
        RemnantCommands.register(event.dispatcher)
    }
}
