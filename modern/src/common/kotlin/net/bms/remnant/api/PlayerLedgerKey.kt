package net.bms.remnant.api

import com.mojang.serialization.Codec
import net.minecraft.resources.Identifier

data class PlayerLedgerKey<R : Record>(
    val id: Identifier,
    val codec: Codec<R>,
    val serializer: PlayerSerializer<R>,
)
