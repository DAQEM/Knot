package com.daqem.knot.networking;

import com.daqem.knot.networking.SplitNetworking.Part;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SplitNetworkingTest {
    private record Packet(byte[] body) implements CustomPacketPayload {
        static final Type<Packet> TYPE = new Type<>(Identifier.parse("example:large"));
        @Override public Type<Packet> type() { return TYPE; }
    }

    private final SplitNetworking.Direction<Object> direction = new SplitNetworking.Direction<>("test", 32767);
    private final List<CustomPacketPayload> wire = new ArrayList<>();
    private final List<Packet> received = new ArrayList<>();

    SplitNetworkingTest() {
        StreamCodec<RegistryFriendlyByteBuf, Packet> codec = StreamCodec.of(
                (buf, packet) -> buf.writeByteArray(packet.body),
                buf -> new Packet(buf.readByteArray(ChunkAssembly.LIMIT)));
        direction.register(Packet.TYPE, codec, () -> (packet, ctx) -> received.add(packet));
    }

    @Test void preservesSmallChannelAndChecksSplitSupport() {
        var small = new Packet(new byte[50]);
        direction.send(small, RegistryAccess.EMPTY, wire::add, type -> false, false);
        assertSame(small, wire.removeFirst());
        var large = new Packet(new byte[32768]);
        direction.send(large, RegistryAccess.EMPTY, wire::add, Packet.TYPE::equals, true);
        assertThrows(IllegalStateException.class, () ->
                direction.send(large, RegistryAccess.EMPTY, wire::add, Packet.TYPE::equals, false));
        assertThrows(IndexOutOfBoundsException.class, () ->
                direction.send(new Packet(new byte[ChunkAssembly.LIMIT]), RegistryAccess.EMPTY, wire::add, type -> true, false));
        assertTrue(wire.isEmpty());
    }

    @Test void roundTripValidatesFramingAndRejectsUnreadBytes() {
        byte[] body = new byte[72000];
        new Random(12).nextBytes(body);
        direction.send(new Packet(body), RegistryAccess.EMPTY, wire::add, type -> true, false);
        assertEquals(3, wire.size());
        for (var raw : wire) {
            var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
            try {
                direction.codec().encode(buf, (Part) raw);
                assertTrue(buf.readableBytes() < 32767);
                direction.receive(this, RegistryAccess.EMPTY, direction.codec().decode(buf), this);
            } finally {
                buf.release();
            }
        }
        assertArrayEquals(body, received.removeFirst().body);
        // Keep transport lengths intact but change the inner byte-array prefix to zero.
        ((Part) wire.getFirst()).bytes()[0] = 0;
        for (var raw : wire) direction.receive(this, RegistryAccess.EMPTY, (Part) raw, this);
        assertTrue(received.isEmpty());
    }
}
