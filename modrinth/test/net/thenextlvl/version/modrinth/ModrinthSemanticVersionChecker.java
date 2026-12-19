package net.thenextlvl.version.modrinth;

import net.thenextlvl.version.SemanticVersion;

final class ModrinthSemanticVersionChecker extends ModrinthVersionChecker<SemanticVersion> {
    public ModrinthSemanticVersionChecker(final String id) {
        super(id);
    }

    @Override
    public SemanticVersion getVersionRunning() {
        return new SemanticVersion(0, 0, 0, null);
    }

    @Override
    public SemanticVersion parseVersion(final String version) {
        return SemanticVersion.parse(version.startsWith("v") ? version.substring(1) : version);
    }

    @Override
    public boolean isSupported(final ModrinthVersion version) {
        return true;
    }

    @Override
    protected String getVersionQuery() {
        return "version?loaders=[\"paper\"]&game_versions=[\"1.21.11\"]";
    }
}
