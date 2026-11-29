package net.fab3F.bot.commandTypes;

import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

public abstract class ServerMusicCommand extends ServerCommand {

    @NonNull
    protected final MusicHandler musicHandler;

    protected ServerMusicCommand(@NonNull MusicHandler musicHandler) {
        this.musicHandler = musicHandler;
    }

    @Override
    @NonNull
    public final PermissionGroup getBotPermission() {
        return PermissionGroup.BOT_VOICE;
    }

    @Override
    @NonNull
    public String getDescription() {
        return cmdName() + "-Musikbefehl";
    }
}