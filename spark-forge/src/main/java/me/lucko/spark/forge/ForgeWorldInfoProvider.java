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

package me.lucko.spark.forge;

import me.lucko.spark.minecraft.MinecraftWorldInfoProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityLookup;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.entity.TransientEntitySectionManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;

public class ForgeWorldInfoProvider {

    public static final class Server extends MinecraftWorldInfoProvider.Server {
        private static final Field ENTITY_MANAGER_FIELD;
        private static final Field VISIBLE_ENTITY_STORAGE_FIELD;

        static {
            Field entityManagerField = null;
            Field visibleStorageField = null;
            try {
                entityManagerField = ServerLevel.class.getDeclaredField("entityManager");
                entityManagerField.setAccessible(true);
                visibleStorageField = PersistentEntitySectionManager.class.getDeclaredField("visibleEntityStorage");
                visibleStorageField.setAccessible(true);
            } catch (NoSuchFieldException e) {
                e.printStackTrace();
            }
            ENTITY_MANAGER_FIELD = entityManagerField;
            VISIBLE_ENTITY_STORAGE_FIELD = visibleStorageField;
        }

        public Server(MinecraftServer server) {
            super(server);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected int countEntities(ServerLevel level) {
            try {
                if (ENTITY_MANAGER_FIELD == null || VISIBLE_ENTITY_STORAGE_FIELD == null) {
                    return 0;
                }
                PersistentEntitySectionManager<Entity> entityManager =
                        (PersistentEntitySectionManager<Entity>) ENTITY_MANAGER_FIELD.get(level);
                EntityLookup<Entity> entityIndex =
                        (EntityLookup<Entity>) VISIBLE_ENTITY_STORAGE_FIELD.get(entityManager);
                return entityIndex.count();
            } catch (Exception e) {
                return 0;
            }
        }
    }

    public static final class Client extends MinecraftWorldInfoProvider.Client {
        private static final Field ENTITY_STORAGE_FIELD;
        private static final Field ENTITY_LOOKUP_FIELD;
        private static final Method GET_ENTITIES_METHOD;

        static {
            Field entityStorageField = null;
            Field entityLookupField = null;
            Method getEntitiesMethod = null;
            try {
                entityStorageField = ClientLevel.class.getDeclaredField("entityStorage");
                entityStorageField.setAccessible(true);
                entityLookupField = TransientEntitySectionManager.class.getDeclaredField("entityStorage");
                entityLookupField.setAccessible(true);
                getEntitiesMethod = ClientLevel.class.getDeclaredMethod("getEntities");
                getEntitiesMethod.setAccessible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
            ENTITY_STORAGE_FIELD = entityStorageField;
            ENTITY_LOOKUP_FIELD = entityLookupField;
            GET_ENTITIES_METHOD = getEntitiesMethod;
        }

        public Client(Minecraft client) {
            super(client);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected int countEntities(ClientLevel level) {
            try {
                if (ENTITY_STORAGE_FIELD == null || ENTITY_LOOKUP_FIELD == null) {
                    return 0;
                }
                TransientEntitySectionManager<Entity> entityManager =
                        (TransientEntitySectionManager<Entity>) ENTITY_STORAGE_FIELD.get(level);
                EntityLookup<Entity> entityIndex =
                        (EntityLookup<Entity>) ENTITY_LOOKUP_FIELD.get(entityManager);
                return entityIndex.count();
            } catch (Exception e) {
                return 0;
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        protected Iterable<Entity> getAllEntities(ClientLevel level) {
            try {
                if (GET_ENTITIES_METHOD == null) {
                    return Collections.emptyList();
                }
                LevelEntityGetter<Entity> getter = (LevelEntityGetter<Entity>) GET_ENTITIES_METHOD.invoke(level);
                return getter.getAll();
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }
    }

}
