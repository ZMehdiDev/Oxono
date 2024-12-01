package oxono_g62761.model.command;

import oxono_g62761.model.facade.ModelFacade;
import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Token;

public class InsertCmd implements Command{

    private final ModelFacade modelFacade;
    private final Position position;

    public InsertCmd(ModelFacade modelFacade, Position position) {
        this.modelFacade = modelFacade;
        this.position = position;
    }

    @Override
    public void execute() {
        modelFacade.insertToken(position);
    }

    @Override
    public void unexecute() {
        Token tokenToRemove = (Token) modelFacade.getPawnAt(position);
        modelFacade.removeToken(position);
        modelFacade.getCurrentPlayer().addToken(tokenToRemove);

    }
}
