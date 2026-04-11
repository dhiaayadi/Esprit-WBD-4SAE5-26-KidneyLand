import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { HospitalizationService } from '../../../service/hospitalization/hospitalization';
// @ts-ignore
import Swal from 'sweetalert2';
import {DepartmentService} from '../../../service/department/department';

@Component({
  selector: 'app-hospitalization-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterLink], // 🌟 Ajout de ReactiveFormsModule et RouterLink
  templateUrl: './list-hospitalization.html',
  styleUrl: './list-hospitalization.css'
})
export class HospitalizationList implements OnInit {
  hospitalizations: any[] = [];
  departmentNames: { [key: string]: string } = {};

  // --- VARIABLES: MODALE HOSPITALISATION (Add/Edit) ---
  isModalOpen: boolean = false;
  modalMode: 'add' | 'edit' = 'add';
  currentHosp: any = {};
  // 🌟 NOUVELLES VARIABLES POUR LE BED FINDER
  availableBeds: any[] = [];

  // --- VARIABLES: MODALE VIEW DETAILS ---
  isDetailsModalOpen: boolean = false;
  selectedHospitalizationDetails: any = null;

  // --- VARIABLES: MODALE REPORT ---
  isReportModalOpen: boolean = false;
  reportForm!: FormGroup;
  currentHospIdForReport: string = '';
  currentReportIdToEdit: string | null = null;
  deterioratingPatients: any[] = [];
  isDeterioratingModalOpen: boolean = false;
  searchFilters = {
    patientId: '',
    departmentId: '',
    status: '',
    sortBy: 'admissionDate',
    sortDir: 'desc'
  };

  constructor(
    private http: HttpClient,
    private hospitalizationService: HospitalizationService,
    private departmentService: DepartmentService,
    private cdr: ChangeDetectorRef,

    private fb: FormBuilder // Injecté pour le formulaire des rapports

  ) {}

  ngOnInit(): void {
    // 1. On charge d'abord les départements
    this.loadDepartments();
    // 2. Ensuite on charge les hospitalisations
    this.fetchHospitalizations();
    this.applyFilters();

    this.reportForm = this.fb.group({
      diagnosis: ['', Validators.required],
      treatmentsPerformed: ['', Validators.required],
      procedures: [''],
      notes: ['']
    });
  }
  applyFilters() {
    this.hospitalizationService.searchHospitalizations(this.searchFilters).subscribe({
      next: (data) => {
        this.hospitalizations = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error fetching filtered hospitalizations:', err)
    });
  }

  resetFilters() {
    this.searchFilters = {
      patientId: '',
      departmentId: '',
      status: '',
      sortBy: 'admissionDate',
      sortDir: 'desc'
    };
    this.applyFilters();
  }

  onSort(column: string) {
    if (this.searchFilters.sortBy === column) {
      // Inverse la direction si on clique sur la même colonne
      this.searchFilters.sortDir = this.searchFilters.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      // Nouvelle colonne, on trie par ordre croissant par défaut
      this.searchFilters.sortBy = column;
      this.searchFilters.sortDir = 'asc';
    }
    this.applyFilters();
  }

  departmentsList: any[] = []; // 🌟 Nouvelle variable pour le menu déroulant
  getDepartmentName(id: string): string {
    return this.departmentNames[id] || id; // Retourne le nom si trouvé, sinon l'ID
  }
  loadDepartments() {
    this.departmentService.getAllDepartments().subscribe({
      next: (depts: any) => {
        this.departmentsList = Array.isArray(depts) ? depts : (depts.content || depts.data || []);

        this.departmentsList.forEach(d => {
          const deptId = d.id || d._id;
          const deptName = d.name || d.departmentName || 'Unknown';
          if (deptId) this.departmentNames[deptId] = deptName;
        });

        // Une fois les noms chargés, on peut charger les hospitalisations
        this.applyFilters();
      },
      error: () => console.warn("Impossible de récupérer les départements via la Gateway.")
    });
  }  fetchHospitalizations() {
    this.hospitalizationService.getAllHospitalizations().subscribe({
      next: (data) => {
        this.hospitalizations = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error fetching hospitalizations:', err)
    });
  }

  // ==========================================
  // 1. GESTION MODALE HOSPITALISATION (Add/Edit)
  // ==========================================

  openModal(mode: 'add' | 'edit', hosp?: any) {
    this.modalMode = mode;
    this.currentHosp = mode === 'edit' && hosp ? { ...hosp } : { status: 'Admitted' };
    // 🌟 AJOUT : Si on édite, on charge les lits de son département
    if (mode === 'edit' && this.currentHosp.departmentId) {
      this.fetchAvailableBeds(this.currentHosp.departmentId);
    } else {
      this.availableBeds = []; // On vide si c'est un ajout à zéro
    }
    this.isModalOpen = true;
  }

  closeModal() {
    this.isModalOpen = false;
    this.currentHosp = {};
  }
  onDepartmentChange(departmentId: string) {
    this.currentHosp.bedNumber = ''; // On vide le lit sélectionné
    this.fetchAvailableBeds(departmentId);
  }
  fetchAvailableBeds(departmentId: string) {
    this.availableBeds = []; // 🌟 1. On vide d'abord pour éviter d'afficher l'ancien lit

    this.hospitalizationService.getAvailableBeds(departmentId).subscribe({
      next: (response) => {
        this.availableBeds = response || [];

        // 🌟 2. Si aucun lit n'est dispo, on alerte l'utilisateur
        if (this.availableBeds.length === 0) {
          Swal.fire({
            title: 'Department Full',
            text: 'No bed available in this department.',
            icon: 'error'
          });
          this.currentHosp.bedNumber = ''; // On force le champ à vide
        }
        this.cdr.detectChanges();
      }
    });
  }  // 🌟 ASTUCE : Pour vérifier si le lit actuel est dans la liste (utile pour l'Edit)
  isBedInList(bedNumber: string): boolean {
    return this.availableBeds.some(b => b.bedNumber === bedNumber);
  }
  saveHospitalization() {
    if (!this.currentHosp.patientId || !this.currentHosp.departmentId || !this.currentHosp.bedNumber || !this.currentHosp.status) {
      Swal.fire('Validation Error', 'Please fill all required fields.', 'warning');
      return;
    }

    const request = this.modalMode === 'add'
      ? this.hospitalizationService.admitPatient(this.currentHosp)
      : this.hospitalizationService.updateHospitalization(this.currentHosp.id, this.currentHosp);


    request.subscribe({
      next: () => {
        Swal.fire('Success', `Record ${this.modalMode === 'add' ? 'created' : 'updated'} successfully!`, 'success');
        this.availableBeds = [];
        this.currentHosp = {};
        this.closeModal();
        this.loadDepartments();
        this.fetchHospitalizations();
      },
      error: () => Swal.fire('Error', 'Action failed.', 'error')
    });
  }
  isShowingProlonged: boolean = false;
  toggleProlongedStays() {
    this.isShowingProlonged = !this.isShowingProlonged;

    if (this.isShowingProlonged) {
      this.hospitalizationService.getProlongedStays(10).subscribe({ // 10 jours
        next: (data) => {
          this.hospitalizations = data;
          this.cdr.detectChanges();
        }
      });
    } else {
      this.fetchHospitalizations(); // Retour à la liste normale
    }
  }

  // ==========================================
  // 2. GESTION MODALE VIEW DETAILS
  // ==========================================

  openDetailsModal(hospId: string) {
    this.selectedHospitalizationDetails = null; // Reset avant chargement
    this.isDetailsModalOpen = true;

    this.hospitalizationService.getHospitalizationById(hospId).subscribe({
      next: (data) => {
        if (data) {
          this.selectedHospitalizationDetails = data;
          if (!this.selectedHospitalizationDetails.reports) {
            this.selectedHospitalizationDetails.reports = [];
          }
          this.cdr.detectChanges();
        }
      },
      error: () => Swal.fire('Error', 'Failed to load details.', 'error')
    });
  }

  closeDetailsModal() {
    this.isDetailsModalOpen = false;
    this.selectedHospitalizationDetails = null;
  }

  // ==========================================
  // 3. GESTION MODALE ADD/EDIT REPORT
  // ==========================================

  openReportModal(hospId: string, reportToEdit: any = null) {
    this.currentHospIdForReport = hospId;
    this.currentReportIdToEdit = reportToEdit ? reportToEdit.id : null;
    this.reportForm.reset();

    if (reportToEdit) {
      this.reportForm.patchValue({
        diagnosis: reportToEdit.diagnosis,
        treatmentsPerformed: reportToEdit.treatmentsPerformed?.join(', '),
        procedures: reportToEdit.procedures?.join(', '),
        notes: reportToEdit.notes
      });
    }

    this.isReportModalOpen = true;
    this.isDetailsModalOpen = false; // On ferme la modale des détails pour éviter la superposition
  }

  closeReportModal() {
    this.isReportModalOpen = false;
    // Optionnel : Rouvrir la modale de détails si on veut revenir en arrière
    if (this.currentHospIdForReport && this.selectedHospitalizationDetails) {
      this.isDetailsModalOpen = true;
    }
  }

  saveReport() {
    if (this.reportForm.invalid) {
      this.reportForm.markAllAsTouched();
      // 🌟 FIX: Add customClass with a very high z-index to force Swal to the front
      Swal.fire({
        title: 'Missing Info',
        text: 'Please fill out the required medical fields.',
        icon: 'warning',
        customClass: {
          container: 'swal-on-top' // We will define this CSS class
        }
      });
      return;
    }

    const formValue = this.reportForm.value;
    const payload = {
      ...formValue,
      treatmentsPerformed: formValue.treatmentsPerformed
        ? formValue.treatmentsPerformed.split(/[\n,]+/).map((s: string) => s.trim()).filter((s: string) => s !== '')
        : [],
      procedures: formValue.procedures
        ? formValue.procedures.split(/[\n,]+/).map((s: string) => s.trim()).filter((s: string) => s !== '')
        : []
    };

    const request = this.currentReportIdToEdit
      ? this.hospitalizationService.updateReport(this.currentHospIdForReport, this.currentReportIdToEdit, payload)
      : this.hospitalizationService.addReport(this.currentHospIdForReport, payload);

    request.subscribe({
      next: () => {
        // 🌟 FIX: Also ensure success message is on top
        Swal.fire({
          title: 'Saved!',
          text: 'Medical report saved successfully.',
          icon: 'success',
          customClass: {
            container: 'swal-on-top'
          }
        });
        this.isReportModalOpen = false;
        this.fetchHospitalizations(); // Rafraichit la table
        this.openDetailsModal(this.currentHospIdForReport); // Rouvre les détails mis à jour
      },
      error: () => {
        // 🌟 FIX: And the error message too
        Swal.fire({
          title: 'Error',
          text: 'Failed to save the report.',
          icon: 'error',
          customClass: {
            container: 'swal-on-top'
          }
        });
      }
    });
  }
  scanCriticalPatients() {
    console.log("🚨 1. Le bouton 'Scan Critical' a été cliqué !");

    this.hospitalizationService.getDeterioratingPatients().subscribe({
      next: (data) => {
        console.log("✅ 2. Réponse du backend reçue :", data);
        this.deterioratingPatients = data;
        this.isDeterioratingModalOpen = true;
        this.cdr.detectChanges(); // Force Angular à afficher la modale
        console.log("👀 3. La modale a reçu l'ordre de s'ouvrir !");
      },
      error: (err) => {
        console.error("❌ 2. ERREUR lors de l'appel au backend :", err);
        Swal.fire('Erreur', 'Impossible de joindre le backend pour le scan.', 'error');
      }
    });
  }
  closeDeterioratingModal() {
    this.isDeterioratingModalOpen = false;
  }
  // ==========================================
  // ACTIONS RAPIDES (Discharge & Delete)
  // ==========================================

  onDischarge(id: string) {
    Swal.fire({
      title: 'Discharge Patient?',
      text: "This will free up the bed and update department occupancy.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#28a745',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Yes, Discharge'
    }).then((result: { isConfirmed: any; }) => {
      if (result.isConfirmed) {
        this.hospitalizationService.dischargePatient(id).subscribe({
          next: () => {
            Swal.fire('Discharged!', 'The patient has been discharged.', 'success');
            this.fetchHospitalizations();
          },
          error: () => Swal.fire('Error', 'Could not discharge patient.', 'error')
        });
      }
    });
  }

  onDelete(id: string) {
    Swal.fire({
      title: 'Are you sure?',
      text: "You are about to delete this admission record. This cannot be undone!",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Yes, delete it!'
    }).then((result: { isConfirmed: any; }) => {
      if (result.isConfirmed) {
        this.hospitalizationService.deleteHospitalization(id).subscribe({
          next: () => {
            Swal.fire('Deleted!', 'The record has been deleted.', 'success');
            this.fetchHospitalizations();
            this.loadDepartments();
          },
          error: () => Swal.fire('Error!', 'Failed to delete the record.', 'error')
        });
      }
    });
  }
}
