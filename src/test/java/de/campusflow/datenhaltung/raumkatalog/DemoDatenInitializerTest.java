package de.campusflow.datenhaltung.raumkatalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.campusflow.fachlogik.raumkatalog.Raum;
import de.campusflow.fachlogik.raumkatalog.RaumStatus;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

class DemoDatenInitializerTest {

    @Test
    void runSeedsDemoRoomsOnceAcrossRestarts() {
        JpaRaumRepository repository = mock(JpaRaumRepository.class);
        Set<String> storedIds = new HashSet<>();
        List<Raum> storedRooms = new ArrayList<>();

        when(repository.existsById(anyString()))
                .thenAnswer(invocation -> storedIds.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            Raum room = invocation.getArgument(0);
            storedIds.add(room.getId());
            storedRooms.add(room);
            return room;
        }).when(repository).save(any(Raum.class));

        DemoDatenInitializer initializer = new DemoDatenInitializer(repository);
        ApplicationArguments arguments = mock(ApplicationArguments.class);

        initializer.run(arguments);
        initializer.run(arguments);

        assertEquals(5, storedRooms.size());
        assertEquals(5, storedIds.size());
        assertTrue(storedRooms.stream().anyMatch(raum ->
                raum.getId().equals("room-104") && raum.getStatus() == RaumStatus.GESPERRT));
    }
}
