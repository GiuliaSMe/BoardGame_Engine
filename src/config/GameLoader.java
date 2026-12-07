package config;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.FileReader;
import java.io.IOException;
import engine.exceptions.InvalidConfigurationException;
//import java.util.List;

/**
 * lê o arquivo de configuração do jogo (JSON) e cria os objetos necessários para iniciar o jogo, como Board, Players, etc.
 */
public class GameLoader {
    public static GameConfig load(String path) throws InvalidConfigurationException{
        try{
            FileReader reader = new FileReader(path);
            GameConfig config = new Gson().fromJson(reader, GameConfig.class);
            ConfigValidator.validate(config); // confere se o JSON está completo antes de usar
            return config;
        }
        catch (IOException e){
            throw new InvalidConfigurationException("Não foi possível abrir o arquivo '" + path + "'. Verifique se ele existe.");
        }
        catch (JsonSyntaxException e){
            throw new InvalidConfigurationException("O arquivo '" + path + "' não é um JSON válido. Confira vírgulas, aspas e chaves. ");
        }
    }
}
