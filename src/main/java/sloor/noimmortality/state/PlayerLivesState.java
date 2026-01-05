package sloor.noimmortality.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.PersistentStateType;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.UUID;

public class PlayerLivesState extends PersistentState {
    // 1. The Data Storage
    public HashMap<UUID, Integer> playerLives = new HashMap<>();

    // 2. Create a Codec for our state
    private static final Codec<PlayerLivesState> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, Codec.INT)
                            .fieldOf("playerLives")
                            .forGetter(state -> {
                                HashMap<String, Integer> stringMap = new HashMap<>();
                                state.playerLives.forEach((uuid, lives) -> stringMap.put(uuid.toString(), lives));
                                return stringMap;
                            })
            ).apply(instance, stringMap -> {
                PlayerLivesState state = new PlayerLivesState();
                stringMap.forEach((uuidStr, lives) -> state.playerLives.put(UUID.fromString(uuidStr), lives));
                return state;
            })
    );

    // 3. The Type definition using the Codec
    private static final PersistentStateType<PlayerLivesState> TYPE = new PersistentStateType<>(
            "no_ones_immortal_lives",
            PlayerLivesState::new,
            CODEC,
            null
    );

    // 4. The Helper Method
    public static PlayerLivesState getServerState(MinecraftServer server) {
        ServerWorld serverWorld = server.getWorld(World.OVERWORLD);
        if (serverWorld == null) {
            throw new IllegalStateException("Overworld not loaded!");
        }
        PersistentStateManager persistentStateManager = serverWorld.getPersistentStateManager();
        return persistentStateManager.getOrCreate(TYPE);
    }
}