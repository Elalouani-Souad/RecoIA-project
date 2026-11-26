import { Component, inject, ChangeDetectorRef } from '@angular/core';
import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators,
  AbstractControl,
  ValidationErrors,
  ValidatorFn
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Auth } from '../auth';

// Vérifier que les deux mots de passe sont identiques
const passwordMatchValidator: ValidatorFn = (
  control: AbstractControl
): ValidationErrors | null => {

  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  return password === confirmPassword
    ? null
    : { passwordMismatch: true };
};

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export class Register {

  private auth = inject(Auth);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  errorMessage = '';
  successMessage = '';

  // Création du formulaire d'inscription
  registerForm = new FormGroup({

    username: new FormControl('', [
      Validators.required,
      Validators.minLength(3)
    ]),

    email: new FormControl('', [
      Validators.required,
      Validators.email
    ]),

    password: new FormControl('', [
      Validators.required,
      Validators.minLength(6)
    ]),

    confirmPassword: new FormControl('', [
      Validators.required
    ])

  }, {
    validators: passwordMatchValidator
  });

  onSubmit() {

    this.errorMessage = '';
    this.successMessage = '';

    if (this.registerForm.valid) {

      const userData = {
        username: this.registerForm.value.username ?? '',
        email: this.registerForm.value.email ?? '',
        password: this.registerForm.value.password ?? '',
        confirmPassword: this.registerForm.value.confirmPassword ?? ''
      };

      this.auth.register(userData).subscribe({

        next: (response) => {

          // Enregistrer le JWT
          sessionStorage.setItem('token', response.token);
          // Enregistrer le rôle
          sessionStorage.setItem('role', response.role);
          // Enregistrer le username.
          sessionStorage.setItem('username', response.username);
          // Enregistrer l'adresse e-mail
          sessionStorage.setItem('email', response.email);
          // Enregistrer l'identifiant de l'utilisateur
          sessionStorage.setItem('userId', response.userId.toString());

          // Afficher le message de succès
          this.successMessage = response.message;

          this.cdr.markForCheck();

          console.log('Utilisateur inscrit :', response);

          // Redirection selon le rôle
          if (response.role === 'STUDENT') {
            this.router.navigate(['/student/dashboard']);
          }
          else if (response.role === 'ADMIN') {
            this.router.navigate(['/admin/dashboard']);
          }
        },

        error: (error) => {

          this.errorMessage =
            error.error?.message || 'Une erreur est survenue lors de l’inscription.';

          this.cdr.markForCheck();

          console.error('Erreur d’inscription :', error);

        }

      });

    } else {

      this.registerForm.markAllAsTouched();

    }

  }


}
