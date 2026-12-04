public class Mission {
    private String type;
    private String target;
    private boolean completed;

    public Mission(String type, String target) {
        this.type = type;
        this.target = target;
        this.completed = false;
    }

    public String getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete() {
        completed = true;
    }

    public void undoComplete() {
        completed = false;
    }

    @Override
    public String toString() {
        if (completed) {
            return "Completed: " + type + " " + target;
        }

        return type + " " + target;
    }
}
