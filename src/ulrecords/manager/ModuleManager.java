package ulrecords.manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ulrecords.model.CourseModule;
import ulrecords.repository.ModuleCsvRepository;

/**
 *  Manages the operations related to course modules, including loading, adding, and searching for modules.
 * @author Alex Daly
 * @version 27 Nov 2026
 */

public class ModuleManager {

    private final ModuleCsvRepository repository;
    private final List<CourseModule> modules;

    public ModuleManager(ModuleCsvRepository repository) throws IOException {
        this.repository = repository;
        this.modules = new ArrayList<>(repository.load());
    }

    public List<CourseModule> getModules() {
        return new ArrayList<>(modules);
    }

    public CourseModule findModule(String moduleCode) {

        for (CourseModule module : modules) {
            if (module.getModuleCode().equalsIgnoreCase(moduleCode)) {
                return module;
            }
        }

        return null;
    }

    public boolean addModule(CourseModule module) throws IOException {

        if (findModule(module.getModuleCode()) != null) {
            return false;
        }

        modules.add(module);

        try {
            repository.save(modules);
        } catch (IOException e) {
            modules.remove(module);
            throw e;
        }

        return true;
    }
}