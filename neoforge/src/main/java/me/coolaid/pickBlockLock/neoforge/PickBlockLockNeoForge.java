package me.coolaid.pickBlockLock.neoforge;

import me.coolaid.pickBlockLock.PickBlockLock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(PickBlockLock.MOD_ID)
public final class PickBlockLockNeoForge {
    public PickBlockLockNeoForge(IEventBus modEventBus) {
        PickBlockLock.init();
    }
}
