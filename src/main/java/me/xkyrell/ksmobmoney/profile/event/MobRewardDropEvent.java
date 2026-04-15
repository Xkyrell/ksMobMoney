package me.xkyrell.ksmobmoney.profile.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import me.xkyrell.ksmobmoney.profile.EntityProfile;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Getter
public final class MobRewardDropEvent extends Event implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player killer;
    private final LivingEntity victim;
    private final EntityProfile profile;
    @Setter
    @NotNull
    private EntityProfile.Result result;
    @Getter(AccessLevel.NONE)
    private boolean cancel;

    @ApiStatus.Internal
    public MobRewardDropEvent(
            @NotNull Player killer,
            @NotNull LivingEntity victim,
            @NotNull EntityProfile profile,
            @NotNull EntityProfile.Result result
    ) {
        this.killer = killer;
        this.victim = victim;
        this.profile = profile;
        this.result = result;
    }

    @Override
    public boolean isCancelled() {
        return cancel;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancel = cancel;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
