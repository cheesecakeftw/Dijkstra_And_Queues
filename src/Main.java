package dijkstrasmap;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Starts path finder, benchmark or correctness tests
 */
public class Main {

    /*
    pre: args != null, args[0] is "", "bench", "test" or name of a map file
    post: runs what args asks for
     */
    public static void main(String[] args) throws IOException {
        if (args == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        String cur = "";
        if (args.length > 0) {
            cur = args[0];
        }

        if (cur.equals("bench")) {
            PqComparor.runBenchmark();
        } else if (cur.equals("test")) {
            Tests.runAll();
        } else if (cur.isEmpty()) {
            PathFinder pf = new PathFinder(PathFinder.TEST_MAP);
            pf.run();
        } else {
            File mapFile = new File(cur);
            if (!mapFile.exists()) {
                throw new IllegalArgumentException("Map file doesn't exist");
            }
            Scanner in = new Scanner(mapFile);
            List<String> paths = new ArrayList<>();
            while (in.hasNextLine()) {
                paths.add(in.nextLine());
            }
            in.close();
            PathFinder pf = new PathFinder(paths);
            pf.run();
        }
    }
}
