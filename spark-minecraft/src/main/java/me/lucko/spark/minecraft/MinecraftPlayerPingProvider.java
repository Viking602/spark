/*
 * This file is part of spark.
 *
 *  Copyright (c) lucko (Luck) <luck@lucko.me>
 *  Copyright (c) contributors
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package me.lucko.spark.minecraft;

import com.google.common.collect.ImmutableMap;
import me.lucko.spark.common.monitor.ping.PlayerPingProvider;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import java.lang.reflect.Field;
import java.util.Map;

public class MinecraftPlayerPingProvider implements PlayerPingProvider {
    private final MinecraftServer server;
    private static final Field LATENCY_FIELD;

    static {
        Field field = null;
        try {
            field = ServerGamePacketListenerImpl.class.getDeclaredField("latency");
            field.setAccessible(true);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        LATENCY_FIELD = field;
    }

    public MinecraftPlayerPingProvider(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public Map<String, Integer> poll() {
        ImmutableMap.Builder<String, Integer> builder = ImmutableMap.builder();
        for (ServerPlayer player : this.server.getPlayerList().getPlayers()) {
            int latency = getLatency(player.connection);
            builder.put(player.getGameProfile().getName(), latency);
        }
        return builder.build();
    }

    private static int getLatency(ServerGamePacketListenerImpl connection) {
        if (LATENCY_FIELD == null) {
            return 0;
        }
        try {
            return LATENCY_FIELD.getInt(connection);
        } catch (IllegalAccessException e) {
            return 0;
        }
    }
}
