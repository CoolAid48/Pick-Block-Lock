package me.coolaid.pickBlockLock.network;

import me.coolaid.pickBlockLock.PickBlockLock;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Arrays;

public final class PickBlockLockNetwork {
    private PickBlockLockNetwork() {
    }

    public record PrioritySlotsPayload(int[] slots) implements CustomPacketPayload {
        public static final Identifier ID = Identifier.fromNamespaceAndPath(PickBlockLock.MOD_ID, "priority_slots");
        public static final CustomPacketPayload.Type<PrioritySlotsPayload> TYPE = new CustomPacketPayload.Type<>(ID);
        public static final StreamCodec<RegistryFriendlyByteBuf, PrioritySlotsPayload> CODEC =
                StreamCodec.ofMember(PrioritySlotsPayload::write, PrioritySlotsPayload::read);

        public PrioritySlotsPayload {
            slots = Arrays.copyOf(slots, slots.length);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarIntArray(slots);
        }

        private static PrioritySlotsPayload read(RegistryFriendlyByteBuf buffer) {
            return new PrioritySlotsPayload(buffer.readVarIntArray(9));
        }
    }
}
