package backend.engine;

import backend.model.*;

import java.util.List;
import java.util.Random;

public class ComputerPlayer {

    private final MoveValidator validator;
    private final Random random;

    public ComputerPlayer(MoveValidator validator) {
        this.validator = validator;
        this.random = new Random();
    }

    public Move findBestMove(Player player) {
        List<Move> legalMoves = validator.getLegalMoves(player);
        if (legalMoves.isEmpty()) {
            return null;
        }

        List<Move> jumps = legalMoves.stream().filter(Move::isJump).toList();
        List<Move> candidateMoves = jumps.isEmpty() ? legalMoves : jumps;

        return candidateMoves.get(random.nextInt(candidateMoves.size()));
    }
}
