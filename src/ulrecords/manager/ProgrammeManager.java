package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.Programme;
import ulrecords.repository.ProgrammeCsvRepository;

/**
 * 
 * Manages the operations related to university programmes, including loading, adding, and searching for programmes.
 * @author Alex Daly
 * @version 27 Nov 2026
 */

public class ProgrammeManager {

    private final ProgrammeCsvRepository repository;
    private final List<Programme> programmes;

    public ProgrammeManager(ProgrammeCsvRepository repository) throws IOException {
        this.repository = repository;
        this.programmes = new ArrayList<>(repository.load());
    }

    public List<Programme> getProgrammes() {
        return new ArrayList<>(programmes);
    }

    public Programme findProgramme(String programmeCode) {

        for (Programme programme : programmes) {
            if (programme.getProgrammeCode().equalsIgnoreCase(programmeCode)) {
                return programme;
            }
        }

        return null;
    }

    public boolean addProgramme(Programme programme) throws IOException {

        if (findProgramme(programme.getProgrammeCode()) != null) {
            return false;
        }

        programmes.add(programme);

        try {
            repository.save(programmes);
        } catch (IOException e) {
            programmes.remove(programme);
            throw e;
        }

        return true;
    }
}