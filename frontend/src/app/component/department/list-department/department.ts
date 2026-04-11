import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; // 🌟 IMPORT IMPORTANT POUR LES MODALES
import { DepartmentService } from '../../../service/department/department';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-department',
  standalone: true,
  imports: [CommonModule, FormsModule], // 🌟 AJOUT DE FormsModule ICI (et retrait de RouterLink)
  templateUrl: './department.html',
  styleUrl: './department.css',
})
export class DepartmentComponent implements OnInit {

  departments: any[] = [];

  // --- VARIABLES POUR LA MODALE ---
  isModalOpen: boolean = false;
  modalMode: 'add' | 'edit' = 'add';
  currentDept: any = {};
  searchFilters = {
    name: '',
    type: '',
    status: '',
    sortBy: 'name',
    sortDir: 'asc' // Tri ascendant par défaut pour les noms
  };

  constructor(
    private departmentService: DepartmentService,
    private cdr: ChangeDetectorRef

  ) {}

  ngOnInit(): void {
    this.fetchDepartments();
    this.applyFilters();
  }

  fetchDepartments() {
    this.applyFilters();
  }

// ==========================================
// GESTION DES RECHERCHES ET TRIS
// ==========================================

  applyFilters() {
    this.departmentService.searchDepartments(this.searchFilters).subscribe({
      next: (data) => {
        this.departments = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error fetching filtered departments:', err);
      }
    });
  }

  resetFilters() {
    this.searchFilters = {
      name: '',
      type: '',
      status: '',
      sortBy: 'name',
      sortDir: 'asc'
    };
    this.applyFilters();
  }

  onSort(column: string) {
    if (this.searchFilters.sortBy === column) {
      this.searchFilters.sortDir = this.searchFilters.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.searchFilters.sortBy = column;
      this.searchFilters.sortDir = 'asc';
    }
    this.applyFilters();
  }

  // --- GESTION DE LA MODALE ---

  openModal(mode: 'add' | 'edit', dept?: any) {
    this.modalMode = mode;
    if (mode === 'edit' && dept) {
      this.currentDept = { ...dept }; // On clone pour ne pas modifier la ligne en direct
    } else {
      // Valeurs par défaut pour un nouvel ajout
      this.currentDept = { status: 'Active', currentOccupancy: 0 };
    }
    this.isModalOpen = true;
    this.cdr.detectChanges();
  }

  closeModal() {
    this.isModalOpen = false;
    this.currentDept = {}; // On vide le formulaire
    this.cdr.detectChanges(); // Force la fermeture visuelle
  }

  saveDepartment() {
    // --- 1. CONTRÔLE DE SAISIE AVEC SWAL ---

    // Vérification des champs textes obligatoires
    if (!this.currentDept.name || this.currentDept.name.trim() === '') {
      Swal.fire('Validation Error', 'Department Name is required.', 'warning');
      return;
    }
    if (!this.currentDept.type || this.currentDept.type.trim() === '') {
      Swal.fire('Validation Error', 'Department Type is required.', 'warning');
      return;
    }
    if (!this.currentDept.location || this.currentDept.location.trim() === '') {
      Swal.fire('Validation Error', 'Location is required.', 'warning');
      return;
    }

    // Vérification des valeurs numériques (Capacité)
    if (this.currentDept.totalCapacity === null || this.currentDept.totalCapacity === undefined || this.currentDept.totalCapacity <= 0) {
      Swal.fire('Validation Error', 'Total Capacity must be greater than 0.', 'warning');
      return;
    }

    // Vérification de l'occupation (ne peut pas être négative)
    if (this.currentDept.currentOccupancy === null || this.currentDept.currentOccupancy === undefined || this.currentDept.currentOccupancy < 0) {
      Swal.fire('Validation Error', 'Current Occupancy cannot be negative.', 'warning');
      return;
    }

    // 🌟 Vérification logique : L'occupation ne peut pas dépasser la capacité !
    if (this.currentDept.currentOccupancy > this.currentDept.totalCapacity) {
      Swal.fire(
        'Logical Error',
        `Occupancy (${this.currentDept.currentOccupancy}) cannot exceed Total Capacity (${this.currentDept.totalCapacity}).`,
        'error'
      );
      return;
    }


    // --- 2. SAUVEGARDE SI TOUT EST OK ---

    if (this.modalMode === 'add') {
      this.departmentService.createDepartment(this.currentDept).subscribe({
        next: () => {
          Swal.fire('Success', 'Department added successfully', 'success');
          this.closeModal();
          this.fetchDepartments();
        },
        error: (err) => {
          console.error(err);
          Swal.fire('Error', 'Failed to add the department', 'error');
        }
      });
    } else {
      this.departmentService.updateDepartment(this.currentDept.id, this.currentDept).subscribe({
        next: () => {
          Swal.fire('Success', 'Department updated successfully', 'success');
          this.closeModal();
          this.fetchDepartments();
        },
        error: (err) => {
          console.error(err);
          Swal.fire('Error', 'Failed to update the department', 'error');
        }
      });
    }
  }
  // --- GESTION DE LA SUPPRESSION ---

  onDelete(id: string) {
    Swal.fire({
      title: 'Are you sure?',
      text: "You won't be able to revert this!",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Yes, delete it!'
    }).then((result) => {
      if (result.isConfirmed) {
        this.departmentService.deleteDepartment(id).subscribe({
          next: () => {
            this.departments = this.departments.filter(dept => dept.id !== id);
            this.cdr.detectChanges();
            Swal.fire('Deleted!', 'The department has been deleted.', 'success');
          },
          error: (err) => {
            console.error('Error deleting:', err);
            Swal.fire('Error!', 'Failed to delete the department.', 'error');
          }
        });
      }
    });
  }
}
