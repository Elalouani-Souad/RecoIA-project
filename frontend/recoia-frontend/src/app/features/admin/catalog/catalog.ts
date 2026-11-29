import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, FormsModule } from '@angular/forms';
import { CatalogService, Formation, Category,FormationRequest, CategoryRequest } from './catalog.service';
import { AdminNavbar } from '../../../shared/admin-navbar/admin-navbar';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-catalog',
  imports: [AdminNavbar, ReactiveFormsModule, FormsModule, CommonModule],
  templateUrl: './catalog.html',
  styleUrl: './catalog.scss'
})
export class Catalog implements OnInit {

  private catalogService = inject(CatalogService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);

  formations: Formation[] = [];
  categories: Category[] = [];

  isLoading = true;
  errorMessage = '';

  // Contrôle d'affichage de la fenêtre modale
  showFormModal = false;


  // Contrôle de la fenêtre d'ajout d'une catégorie
  showCategoryModal = false;

  // Indique si l'ajout de catégorie est en cours
  isSubmittingCategory = false;

  // Message d'erreur pour le formulaire de catégorie
  categoryError = '';

  // Formulaire d'ajout de catégorie
  categoryForm = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', Validators.maxLength(1000)]
  });

  // Indique si l'enregistrement est en cours
  isSubmitting = false;

  // Message d'erreur du formulaire
  formError = '';

  selectedImage: File | null = null;
  imagePreview: string | null = null;
  editingFormationId: number | null = null;

  showDeleteModal = false;
  formationToDelete: Formation | null = null;
  isDeleting = false;

  searchTerm = '';

  // Formulaire d'ajout
  formationForm = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(150)]],
    description: ['', Validators.maxLength(5000)],
    imageUrl: [''],
    level: ['', Validators.required],
    durationHours: [null as number | null, [Validators.required, Validators.min(1)]],
    categoryId: [null as number | null, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    this.loadCatalog();
  }

  // Charger les formations et les catégories
  loadCatalog(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.catalogService.getAllFormations().subscribe({
      next: (data) => {
        this.formations = [...data].sort(
          (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
        );
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors du chargement des formations :', error);
        this.errorMessage = 'Impossible de charger les formations.';
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });

    this.catalogService.getAllCategories().subscribe({
      next: (data) => {
        this.categories = data;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des catégories :', error);
      }
    });
  }

  // Ouvrir le formulaire d'ajout
  openAddForm(): void {
    this.formationForm.reset();

    // Revenir au mode ajout
    this.editingFormationId = null;

    // Réinitialiser l'image précédente
    this.selectedImage = null;
    this.imagePreview = null;

    this.formError = '';
    this.showFormModal = true;

    this.cdr.detectChanges();
  }


  // Ouvrir la fenêtre d'ajout d'une catégorie
  openAddCategoryForm(): void {
    this.categoryForm.reset();
    this.categoryError = '';
    this.showCategoryModal = true;
    this.cdr.detectChanges();
  }

  // Fermer la fenêtre d'ajout d'une catégorie
  closeCategoryModal(): void {
    this.showCategoryModal = false;
    this.categoryForm.reset();
    this.categoryError = '';
  }


  // Enregistrer une nouvelle catégorie
  saveCategory(): void {
    if (this.categoryForm.invalid) {
      this.categoryForm.markAllAsTouched();
      return;
    }

    this.isSubmittingCategory = true;
    this.categoryError = '';

    const formValue = this.categoryForm.getRawValue();

    const data: CategoryRequest = {
      name: formValue.name?.trim() ?? '',
      description: formValue.description?.trim() ?? ''
    };

    this.catalogService.createCategory(data).subscribe({
      next: (newCategory) => {
        this.categories = [...this.categories, newCategory];

        this.isSubmittingCategory = false;
        this.showCategoryModal = false;
        this.categoryForm.reset();

        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors de l’ajout de la catégorie :', error);

        this.categoryError =
          error.error?.message ??
          'Impossible d’ajouter la catégorie. Vérifiez les informations saisies.';

        this.isSubmittingCategory = false;
        this.cdr.detectChanges();
      }
    });
  }

  createFormation(): void {
    if (this.formationForm.invalid) {
      this.formationForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.formError = '';

    // Fonction qui enregistre la formation après l'upload
    const saveFormation = (imageUrl: string) => {
      const formValue = this.formationForm.getRawValue();

      const data: FormationRequest = {
        title: formValue.title?.trim() ?? '',
        description: formValue.description ?? '',
        imageUrl: imageUrl,
        level: formValue.level ?? '',
        durationHours: Number(formValue.durationHours),
        categoryId: Number(formValue.categoryId)
      };

      const request = this.editingFormationId !== null
        ? this.catalogService.updateFormation(this.editingFormationId, data)
        : this.catalogService.createFormation(data);

      request.subscribe({
        next: () => {
          this.isSubmitting = false;
          this.showFormModal = false;
          this.selectedImage = null;
          this.imagePreview = null;
          this.editingFormationId = null;
          this.formationForm.reset();
          this.loadCatalog();
        },
        error: (error) => {
          console.error('Erreur lors de l’ajout de la formation :', error);

          this.formError =
            error.error?.message ??
            'Impossible d’ajouter la formation. Vérifiez les informations saisies.';

          this.isSubmitting = false;
        }
      });
    };

    // Si une image est sélectionnée, commencer par l'envoyer
    if (this.selectedImage) {
      this.catalogService.uploadImage(this.selectedImage).subscribe({
        next: (response) => {
          saveFormation(response.imageUrl);
        },
        error: (error) => {
          console.error('Erreur lors de l’envoi de l’image :', error);

          this.formError =
            error.error?.message ??
            'Impossible de télécharger l’image. Veuillez réessayer.';

          this.isSubmitting = false;
        }
      });
    } else {
      // Conserver l'image actuelle si elle existe
      const currentImageUrl =
        this.formationForm.getRawValue().imageUrl ?? '';

      saveFormation(currentImageUrl);
    }
  }

  onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {
      return;
    }

    const file = input.files[0];

    // Vérifier le format de l'image
    if (!file.type.startsWith('image/')) {
      this.formError = 'Veuillez sélectionner un fichier image valide.';
      input.value = '';
      return;
    }

    // Vérifier la taille (5 Mo maximum)
    if (file.size > 5 * 1024 * 1024) {
      this.formError = 'La taille de l’image ne doit pas dépasser 5 Mo.';
      input.value = '';
      return;
    }

    this.formError = '';
    this.selectedImage = file;

    // Générer l'aperçu de l'image
    const reader = new FileReader();

    reader.onload = () => {
      this.imagePreview = reader.result as string;
      this.cdr.detectChanges();
    };

    reader.readAsDataURL(file);
  }

  openEditForm(formation: Formation): void {
    // Enregistrer l'identifiant de la formation à modifier
    this.editingFormationId = formation.id;

    // Réinitialiser les anciennes données
    this.selectedImage = null;
    this.formError = '';

    // Afficher l'image actuelle
    this.imagePreview = formation.imageUrl
      ? 'http://localhost:8080' + formation.imageUrl
      : null;

    // Remplir le formulaire avec les informations existantes
    this.formationForm.patchValue({
      title: formation.title,
      description: formation.description,
      imageUrl: formation.imageUrl,
      level: formation.level,
      durationHours: formation.durationHours,
      categoryId: formation.categoryId
    });

    // Ouvrir la fenêtre
    this.showFormModal = true;
  }

  openDeleteModal(formation: Formation): void {
    this.formationToDelete = formation;
    this.showDeleteModal = true;
  }

  closeDeleteModal(): void {
    this.showDeleteModal = false;
    this.formationToDelete = null;
  }

  deleteFormation(): void {
    if (!this.formationToDelete) {
      return;
    }

    this.isDeleting = true;

    const formationId = this.formationToDelete.id;

    this.catalogService.deleteFormation(formationId).subscribe({
      next: () => {
        this.isDeleting = false;
        this.closeDeleteModal();
        this.loadCatalog();
        // Actualiser immédiatement l'interface
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Erreur lors de la suppression :', error);

        this.isDeleting = false;
        this.errorMessage =
          error.error?.message ?? 'Impossible de supprimer cette formation.';
        this.closeDeleteModal();
        // Actualiser l'interface après l'erreur
        this.cdr.detectChanges();
      }
    });
  }

  get filteredFormations(): Formation[] {
    const search = this.searchTerm.trim().toLowerCase();

    if (!search) {
      return this.formations;
    }

    return this.formations.filter(formation =>
      formation.title.toLowerCase().includes(search)
    );
  }
}
