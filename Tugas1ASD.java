import java.util.Scanner;

public class Tugas1ASD {

    static class Coordinate {
        int x, y;

        Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Coordinate that = (Coordinate) obj;
            return x == that.x && y == that.y;
        }
    }

    static class ParticipantResult {
        String name;
        int steps;
        String[][] mapForPrinting;

        ParticipantResult(String name, int steps, String[][] map) {
            this.name = name;
            this.steps = (steps == -1) ? Integer.MAX_VALUE : steps;
            this.mapForPrinting = map;
        }
    }

    static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
            this.next = null;
        }
    }

    static class CustomLinkedList<E> {
        private Node<E> head;
        private Node<E> tail;
        private int size;

        CustomLinkedList() {
            this.head = null;
            this.tail = null;
            this.size = 0;
        }

        public boolean isEmpty() { return size == 0; }
        public int size() { return size; }

        public void addLast(E data) {
            Node<E> newNode = new Node<>(data);
            if (isEmpty()) {
                head = newNode;
            } else {
                tail.next = newNode;
            }
            tail = newNode;
            size++;
        }

        public E removeFirst() {
            if (isEmpty()) return null;
            E data = head.data;
            head = head.next;
            if (head == null) tail = null;
            size--;
            return data;
        }
        
        public E get(int index) {
            if (index < 0 || index >= size) return null;
            Node<E> current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current.data;
        }
    }

    static class CustomPriorityQueue {
        private Node<ParticipantResult> head;
        private int size;

        CustomPriorityQueue() {
            this.head = null;
            this.size = 0;
        }

        public boolean isEmpty() { return size == 0; }

        private int compare(ParticipantResult a, ParticipantResult b) {
            if (a.steps < b.steps) return -1;
            if (a.steps > b.steps) return 1;
            return a.name.compareTo(b.name);
        }

        public void enqueue(ParticipantResult data) {
            Node<ParticipantResult> newNode = new Node<>(data);
            
            if (head == null || compare(data, head.data) < 0) {
                newNode.next = head;
                head = newNode;
            } else {
                Node<ParticipantResult> current = head;
                while (current.next != null && compare(data, current.next.data) >= 0) {
                    current = current.next;
                }
                newNode.next = current.next;
                current.next = newNode;
            }
            size++;
        }

        public ParticipantResult dequeue() {
            if (isEmpty()) return null;
            ParticipantResult data = head.data;
            head = head.next;
            size--;
            return data;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int bestStepsBlue = solveTower(scanner, "BLUE TEAM ENTERED RED TOWER");
        int bestStepsRed = solveTower(scanner, "RED TEAM ENTERED BLUE TOWER");

        System.out.println();
        
        if (bestStepsBlue < bestStepsRed) {
            System.out.println("BLUE TOWER TEAM IS WINNER");
            System.out.println(bestStepsBlue + " steps vs " + bestStepsRed + " steps");
        } else if (bestStepsRed < bestStepsBlue) {
            System.out.println("RED TOWER TEAM IS WINNER");
            System.out.println(bestStepsRed + " steps vs " + bestStepsBlue + " steps");
        } else {
            System.out.println("BOTH TEAMS ARE TIED, NO WINNER");
        }

        scanner.close();
    }

    private static int solveTower(Scanner scanner, String header) {
        System.out.println(header);

        int N = Integer.parseInt(scanner.nextLine());
        boolean[][] maze = new boolean[N][N];

        String[] walkableCoordsStr = scanner.nextLine().split(" ");
        Coordinate startPos = null;
        Coordinate finishPos = null;
        
        for (int i = 0; i < walkableCoordsStr.length; i++) {
            String[] xy = walkableCoordsStr[i].split(",");
            int x = Integer.parseInt(xy[0]);
            int y = Integer.parseInt(xy[1]);
            
            maze[y][x] = true;

            if (i == 0) startPos = new Coordinate(x, y);
            if (i == walkableCoordsStr.length - 1) finishPos = new Coordinate(x, y);
        }

        int numParticipants = Integer.parseInt(scanner.nextLine());

        CustomPriorityQueue pq = new CustomPriorityQueue();
        CustomLinkedList<ParticipantResult> orderedResults = new CustomLinkedList<>();

        for (int i = 0; i < numParticipants; i++) {
            
            String[] participantInfo = scanner.nextLine().split(" ");
            String name = participantInfo[0];
            String[] directions = new String[participantInfo.length - 1];
            System.arraycopy(participantInfo, 1, directions, 0, directions.length);

            boolean[][] visited = new boolean[N][N];
            String[][] mapForPrinting = createBaseMap(N, maze);
            
            int totalSteps = findPathRecursive(maze, startPos, finishPos, directions, 
                                               visited, mapForPrinting, 1);
            
            ParticipantResult result = new ParticipantResult(name, totalSteps, mapForPrinting);
            pq.enqueue(result);
        }

        int fastestSteps = -1;
        
        while (!pq.isEmpty()) {
            ParticipantResult current = pq.dequeue();
            if (fastestSteps == -1) fastestSteps = current.steps;
            
            orderedResults.addLast(current);
            
            System.out.println(current.name);
            printMap(N, current.mapForPrinting);
        }

        System.out.println(); 
        for (int i = 0; i < orderedResults.size(); i++) {
            ParticipantResult r = orderedResults.get(i);
            if (i == 0) {
                System.out.println("FASTEST " + r.name + " " + r.steps + " steps");
            } else {
                System.out.println(r.name + " " + r.steps + " steps");
            }
        }
        
        System.out.println();

        return fastestSteps;
    }

    private static int findPathRecursive(
            boolean[][] maze, 
            Coordinate current, 
            Coordinate finish, 
            String[] directions, 
            boolean[][] visited,
            String[][] mapForPrinting,
            int currentStep) {
        
        int N = maze.length;
        int x = current.x;
        int y = current.y;

        if (x < 0 || x >= N || y < 0 || y >= N ||
            !maze[y][x] ||
            visited[y][x]) {
            return -1;
        }

        visited[y][x] = true;
        mapForPrinting[y][x] = String.format("[%02d]", currentStep);

        if (current.equals(finish)) {
            return currentStep;
        }

        for (int i = 0; i < directions.length; i++) {
            String dir = directions[i];
            int nextX = x, nextY = y;

            if (dir.equals("UP")) nextY++;
            else if (dir.equals("DOWN")) nextY--;
            else if (dir.equals("RIGHT")) nextX++;
            else if (dir.equals("LEFT")) nextX--;

            Coordinate nextMove = new Coordinate(nextX, nextY);
            
            int stepsFound = findPathRecursive(maze, nextMove, finish, directions, 
                                               visited, mapForPrinting, currentStep + 1);

            if (stepsFound != -1) {
                return stepsFound; 
            }
        }
        return -1;
    }

    private static String[][] createBaseMap(int N, boolean[][] maze) {
        String[][] map = new String[N][N];
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                if (maze[y][x]) {
                    map[y][x] = "[OO]";
                } else {
                    map[y][x] = "[XX]";
                }
            }
        }
        return map;
    }
    
    private static void printMap(int N, String[][] map) {
        for (int y = N - 1; y >= 0; y--) {
            for (int x = 0; x < N; x++) {
                System.out.print(map[y][x]);
            }
            System.out.println();
        }
    }
}