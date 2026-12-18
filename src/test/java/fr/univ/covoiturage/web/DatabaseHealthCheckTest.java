package fr.univ.covoiturage.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DatabaseHealthCheckTest {
    private DataSource dataSource;
    private Connection connection;
    private Statement statement;
    private ResultSet resultSet;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(Statement.class);
        resultSet = mock(ResultSet.class);

        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery("SELECT 1")).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
    }

    @Test
    void reportsUpWhenSelectOneReturnsARow() throws SQLException {
        assertTrue(DatabaseHealthCheck.isDatabaseUp(dataSource));
        verify(connection).close();
    }

    @Test
    void reportsDownWhenTheConnectionFails() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("Connection refused"));

        assertFalse(DatabaseHealthCheck.isDatabaseUp(dataSource));
    }

    @Test
    void reportsDownWhenTheQueryFails() throws SQLException {
        when(statement.executeQuery("SELECT 1")).thenThrow(new SQLException("password authentication failed"));

        assertFalse(DatabaseHealthCheck.isDatabaseUp(dataSource));
        verify(connection).close();
    }

    @Test
    void reportsDownWhenTheQueryReturnsNoRow() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertFalse(DatabaseHealthCheck.isDatabaseUp(dataSource));
    }

    @Test
    void reportsDownWithoutDataSource() {
        assertFalse(DatabaseHealthCheck.isDatabaseUp(null));
    }
}
