package fr.julie;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "companies")
public class Company implements Summarizable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private boolean remote;

    protected Company() {
    }

    public Company(String name, String city, boolean remote) {
        this.name = name;
        this.city = city;
        this.remote = remote;
    }

    public Long getId() {
        return id;
    }

    public String name() {
        return name;
    }

    public String city() {
        return city;
    }

    public boolean remote() {
        return remote;
    }

    @Override
    public String toString() {
        String message = remote ? "remote" : "hybride ou sur place";
        return name + " (" + city + ", " + message + ")";
    }

    @Override
    public String summary() {
        return toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Company company = (Company) o;
        return remote == company.remote && Objects.equals(name, company.name) && Objects.equals(city, company.city);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, city, remote);
    }
}
