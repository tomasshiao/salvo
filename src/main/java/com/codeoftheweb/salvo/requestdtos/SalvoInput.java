package com.codeoftheweb.salvo.requestdtos;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public final class SalvoInput {
    private Set<String> salvoLocation;
    private SalvoInput() {}

    public Set<String> getSalvoLocation() {
        return salvoLocation.stream().collect(Collectors.toSet());
    }

    public void setSalvoLocation(Collection<String> salvoLocation) {
        this.salvoLocation = salvoLocation.stream().collect(Collectors.toSet());
    }
}
