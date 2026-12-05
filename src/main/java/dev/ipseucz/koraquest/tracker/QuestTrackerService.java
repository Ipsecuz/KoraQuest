package dev.ipseucz.koraquest.tracker;

import dev.ipseucz.koraquest.KoraQuestPlugin;
import dev.ipseucz.koraquest.QuestManager;
import dev.ipseucz.koraquest.config.MessageService;
import dev.ipseucz.koraquest.config.QuestConfig;
import dev.ipseucz.koraquest.model.Difficulty;
import dev.ipseucz.koraquest.model.QuestDefinition;
import dev.ipseucz.koraquest.util.Text;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Live BossBar tracker for pinned quests (Folia-safe, Adventure native).
 * Players can pin an active quest via Shift+Right-Click in GUI or /quest pin <id>.
 */
public final class QuestTrackerService {
    private final KoraQuestPlugin plugin;
    private final QuestConfig config;
    private final MessageService messages;
    private final Map<UUID, PinnedState> pinned = new ConcurrentHashMap<>();

    public QuestTrackerService(KoraQuestPlugin plugin, QuestConfig config, MessageService messages) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
    }

    public boolean pin(Player player, QuestDefinition quest, int progress, QuestManager manager) {
        if (player == null || quest == null) return false;
        unpin(player);
        BossBar.Color color = colorFor(quest.difficulty(), progress >= quest.required());
        float ratio = clampRatio(progress, quest.required());
        BossBar bar = BossBar.bossBar(
                formatTitle(player, quest, progress, manager),
                ratio,
                color,
                BossBar.Overlay.NOTCHED_10
        );
        pinned.put(player.getUniqueId(), new PinnedState(quest.id(), bar));
        if (config.bossBarTrackerEnabled()) {
            player.showBossBar(bar);
        }
        return true;
    }

    public boolean unpin(Player player) {
        if (player == null) return false;
        PinnedState previous = pinned.remove(player.getUniqueId());
        if (previous != null) {
            try {
                player.hideBossBar(previous.bar());
            } catch (Throwable ignored) {
            }
            return true;
        }
        return false;
    }

    public void clear(UUID uuid) {
        if (uuid != null) {
            pinned.remove(uuid);
        }
    }

    public String pinnedQuestId(UUID uuid) {
        PinnedState state = uuid == null ? null : pinned.get(uuid);
        return state == null ? "" : state.questId();
    }

    public boolean isPinned(UUID uuid, String questId) {
        PinnedState state = uuid == null ? null : pinned.get(uuid);
        return state != null && state.questId().equalsIgnoreCase(questId);
    }

    public void updateProgress(Player player, QuestDefinition quest, int progress, QuestManager manager) {
        if (player == null || quest == null) return;
        PinnedState state = pinned.get(player.getUniqueId());
        if (state == null || !state.questId().equalsIgnoreCase(quest.id())) return;
        boolean ready = progress >= quest.required();
        state.bar().name(formatTitle(player, quest, progress, manager));
        state.bar().progress(clampRatio(progress, quest.required()));
        state.bar().color(colorFor(quest.difficulty(), ready));
    }

    public void onQuestRemovedOrCompleted(Player player, String questId) {
        if (player == null || questId == null) return;
        PinnedState state = pinned.get(player.getUniqueId());
        if (state != null && state.questId().equalsIgnoreCase(questId)) {
            unpin(player);
        }
    }

    public void shutdown() {
        pinned.clear();
    }

    private net.kyori.adventure.text.Component formatTitle(Player player, QuestDefinition quest, int progress, QuestManager manager) {
        boolean ready = progress >= quest.required();
        String key = ready ? "tracker.bossbar-ready" : "tracker.bossbar";
        String fallback = ready
                ? "&#FFD36A★ %quest_name% &8» &#75FF75Sẵn sàng nhận thưởng!"
                : "&#7DE2FF%quest_name% &8» %progress_bar% &f%progress%&7/&f%required%";
        Map<String, String> placeholders = manager.placeholders(player, quest, progress);
        placeholders.put("%progress_bar%", manager.progressBar(progress, quest.required(), 12));
        String template = messages.rawOr(key, fallback);
        return Text.chatComponent(plugin.applyExternalPlaceholders(player, Text.placeholders(template, placeholders)));
    }

    private float clampRatio(int current, int required) {
        if (required <= 0) return 1.0F;
        return (float) Math.max(0.0D, Math.min(1.0D, current / (double) required));
    }

    private BossBar.Color colorFor(Difficulty difficulty, boolean ready) {
        if (ready) return BossBar.Color.YELLOW;
        if (difficulty == null) return BossBar.Color.BLUE;
        return switch (difficulty) {
            case EASY -> BossBar.Color.GREEN;
            case MEDIUM -> BossBar.Color.YELLOW;
            case HARD -> BossBar.Color.RED;
        };
    }

    private record PinnedState(String questId, BossBar bar) {
    }
}
