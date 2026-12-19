package net.thenextlvl.version.hangar;

import net.thenextlvl.version.SemanticVersion;

final class HangarSemanticVersionChecker extends HangarVersionChecker<SemanticVersion> {
    public HangarSemanticVersionChecker(final String slug) {
        super(slug);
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
    public boolean isSupported(final HangarVersion version) {
        return true;
    }
}
