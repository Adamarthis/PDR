package server_pdr.database.entity;

public class Answer {
    private int id, qid;
    private String text;
    private boolean is_correct;

    public Answer() {

    }

    public Answer(int qid, String text, boolean is_correct) {
        this.qid = qid;
        this.text = text;
        this.is_correct = is_correct;
    }

    public Answer(int id, int qid, String text, boolean is_correct) {
        this.id = id;
        this.qid = qid;
        this.text = text;
        this.is_correct = is_correct;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQid() {
        return qid;
    }

    public void setQid(int qid) {
        this.qid = qid;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isIs_correct() {
        return is_correct;
    }

    public void setIs_correct(boolean is_correct) {
        this.is_correct = is_correct;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "id: " + id +
                ", qid: " + qid +
                ", text: " + text +
                ", is_correct: " + is_correct +
                "]";
    }
}