import { Component, inject, ChangeDetectorRef } from '@angular/core';
import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../auth';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login {

  // Injection du service d'authentification
  private auth = inject(Auth);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  // Messages affichés à l'utilisateur
  errorMessage = '';
  loginMessage = '';

  // Création du formulaire de connexion
  loginForm = new FormGroup({

    email: new FormControl('', [
      Validators.required,
      Validators.email
    ]),

    password: new FormControl('', [
      Validators.required,
      Validators.minLength(6)
    ])

  });

   // Fonction de connexion
  onSubmit() {

    this.errorMessage = '';
    this.loginMessage = '';

    if (this.loginForm.valid) {

      const credentials = {
        email: this.loginForm.value.email ?? '',
        password: this.loginForm.value.password ?? ''
      };

      this.auth.login(credentials).subscribe({

        next: (response) => {

          // Enregistrement du token JWT
          sessionStorage.setItem('token', response.token);
          // Enregistrement du rôle de l'utilisateur
          sessionStorage.setItem('role', response.role);
          // Enregistrer le username.
          sessionStorage.setItem('username', response.username);
          // Enregistrer l'adresse e-mail
          sessionStorage.setItem('email', response.email);
          // Enregistrer l'identifiant de l'utilisateur
          sessionStorage.setItem('userId', response.userId.toString());

          // Message de confirmation
          this.loginMessage = response.message;
          this.cdr.markForCheck();

          console.log('Utilisateur connecté :', response);

          // Redirection selon le rôle
          if (response.role === 'STUDENT') {
            this.router.navigate(['/student/dashboard']);
          }
          else if (response.role === 'ADMIN') {
            this.router.navigate(['/admin/dashboard']);
          }

        },

        error: (error) => {
          this.errorMessage = error.error?.message
            || 'Email ou mot de passe incorrect.';

          this.cdr.markForCheck();

          console.error('Erreur de connexion :', error);
        }

      });

    } else {

      this.loginForm.markAllAsTouched();

    }

  }
}