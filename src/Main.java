import br.com.dio.dao.UserDAO;
import br.com.dio.exception.CustomException;
import br.com.dio.exception.EmptyStorageException;
import br.com.dio.exception.UseNotFoundException;
import br.com.dio.exception.ValidatorException;
import br.com.dio.model.MenuOption;
import br.com.dio.model.UserModel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import static br.com.dio.model.UserValidator.verifyModel;

public class Main {

    private final static UserDAO dao = new UserDAO();

    private final static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        while(true){
            System.out.println("Bem vindo ao cadastro de usuários, selecione a operação desejada");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Atualizar");
            System.out.println("3 - Excluir");
            System.out.println("4 - Buscar por identificador");
            System.out.println("5 - Exibir tudo");
            System.out.println("6 - Sair");

            var useInput = scanner.nextInt();

            var selectedOption = MenuOption.values()[--useInput];
            switch (selectedOption){
                case SAVE -> {
                    try {
                        var user = dao.save(requestToSave());
                        System.out.println("Usuário cadastrado");
                        System.out.println("====================");
                        System.out.println(user);
                    } catch (CustomException ex){
                        System.out.println(ex.getMessage());
                        ex.printStackTrace();
                    } finally {
                        System.out.println("=========FIM========");
                    }

                }
                case UPDATE -> {
                    try{
                        var user = dao.update(requestToUpdate());
                        System.out.println("Usuário atualizado");
                        System.out.println("====================");
                        System.out.println(user);
                    } catch (UseNotFoundException | CustomException | EmptyStorageException ex){
                        System.out.println(ex.getMessage());
                        ex.printStackTrace();
                    } finally {
                        System.out.println("=========FIM========");
                    }


                }
                case DELETE -> {
                    try {
                        dao.delete(requestID());
                    } catch (UseNotFoundException ex){
                        ex.printStackTrace();
                    }
                    System.out.println("Usuário excluído do sistema");
                    System.out.println("=========FIM========");
                }
                case FIND_BY_ID -> {
                    try {
                        var user = dao.findById(requestID());
                        System.out.printf("Usuário equivalente ao ID %s \n", user.getId());
                        System.out.println("====================");
                        System.out.println(user);
                    } catch (EmptyStorageException | UseNotFoundException ex){
                        ex.printStackTrace();
                    } finally {
                        System.out.println("=========FIM========");
                    }

                }
                case FIND_ALL -> {
                    var users = dao.findAll();
                    System.out.println("Usuários cadastrados");
                    System.out.println("====================");
                    users.forEach(System.out::println);
                    System.out.println("=========FIM========");
                }
                case EXIT -> System.exit(0);
            }
        }

    }

    private static UserModel requestToSave() {
        System.out.println("Informe o nome do usuário");
        var name = scanner.next();
        System.out.println("Informe o email do usuário");
        var email = scanner.next();
        System.out.println("Informe a data de nascimento do usuário (DD/MM/YYYY)");
        var birthDayString = scanner.next();
        var formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        var birthDay = LocalDate.parse(birthDayString, formatter);
        return validateInputs(0,name,email,birthDay);
    }

    private static UserModel requestToUpdate() {
        System.out.println("Informe o número identificador do usuário");
        var id = scanner.nextLong();
        dao.findById(id);
        System.out.println("Informe o nome do usuário");
        var name = scanner.next();
        System.out.println("Informe o email do usuário");
        var email = scanner.next();
        System.out.println("Informe a data de nascimento do usuário (DD/MM/YYYY)");
        var birthDayString = scanner.next();
        var formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        var birthDay = LocalDate.parse(birthDayString, formatter);
        return validateInputs(id,name,email,birthDay);
    }

    private static long requestID(){
        System.out.println("Informe o número identificador do usuário");
        return scanner.nextLong();
    }

    private static UserModel validateInputs(final long id, final String name,
                                            final String email, final LocalDate birthDay) {
        var user = new UserModel(id, name, email, birthDay);
        try {
            verifyModel(user);
            return user;
        } catch (ValidatorException ex) {
            throw new CustomException("O seu modelo contem erros " + ex.getMessage(),ex);
        }
    }

}