package notes;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The desk's notes. Everybody who is signed in may read them and write one. */
@RestController
public class NoteController {

    private final List<Note> notes = new CopyOnWriteArrayList<>(List.of(
            new Note(2, "The report is late."), new Note(1, "The printer is out of paper.")));
    private final AtomicInteger lastId = new AtomicInteger(2);

    /** What somebody sends to write a note. */
    public record NewNote(String text) {
    }

    @GetMapping("/api/notes")
    List<Note> list() {
        return notes;
    }

    @PostMapping("/api/notes")
    @ResponseStatus(HttpStatus.CREATED)
    Note add(@RequestBody NewNote newNote) {
        Note note = new Note(lastId.incrementAndGet(), newNote.text());
        notes.addFirst(note);
        return note;
    }
}
