import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { HospitalizationService } from '../../../service/hospitalization/hospitalization';
// @ts-ignore
import Swal from 'sweetalert2';

@Component({
  selector: 'app-hospitalization-report',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './hospitalization-report.html',
  styleUrl: './hospitalization-report.css'
})
export class HospitalizationReportComponent implements OnInit {
  reportForm!: FormGroup;
  hospitalizationId!: string;
  patientId: string = '';
  reportIdToEdit: string | null = null;

  constructor(
    private fb: FormBuilder,
    private hospitalizationService: HospitalizationService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.hospitalizationId = this.route.snapshot.paramMap.get('id')!;
    // 🌟 Check if we are in Edit Mode
    this.reportIdToEdit = this.route.snapshot.queryParamMap.get('reportId');

    this.reportForm = this.fb.group({
      diagnosis: ['', Validators.required],
      treatmentsPerformed: ['', Validators.required],
      procedures: [''],
      notes: ['']
    });

    // 🌟 If Edit Mode, fetch the data and fill the form!
    if (this.reportIdToEdit) {
      this.hospitalizationService.getHospitalizationById(this.hospitalizationId).subscribe({
        next: (hosp) => {
          this.patientId = hosp.patientId;
          const targetReport = hosp.reports?.find((r: any) => r.id === this.reportIdToEdit);
          if (targetReport) {
            this.reportForm.patchValue({
              diagnosis: targetReport.diagnosis,
              // Convert arrays back to comma-separated strings for the textareas
              treatmentsPerformed: targetReport.treatmentsPerformed?.join(', '),
              procedures: targetReport.procedures?.join(', '),
              notes: targetReport.notes
            });
          }
        }
      });
    } else {
      // Just load patient ID for Add Mode
      this.hospitalizationService.getHospitalizationById(this.hospitalizationId).subscribe(
        data => this.patientId = data.patientId
      );
    }
  }
  onSubmit() {
    if (this.reportForm.invalid) {
      this.reportForm.markAllAsTouched();
      Swal.fire('Missing Info', 'Please fill out the required medical fields.', 'warning');
      return;
    }

    Swal.fire({
      title: 'Saving Report...',
      didOpen: () => Swal.showLoading()
    });

    // 🌟 THE FIX: Convert the single strings from the textareas into Arrays!
    const formValue = this.reportForm.value;

    const payload = {
      ...formValue,
      // Split by commas or new-lines, trim spaces, and remove empty entries
      treatmentsPerformed: formValue.treatmentsPerformed
        ? formValue.treatmentsPerformed.split(/[\n,]+/).map((s: string) => s.trim()).filter((s: string) => s !== '')
        : [],

      procedures: formValue.procedures
        ? formValue.procedures.split(/[\n,]+/).map((s: string) => s.trim()).filter((s: string) => s !== '')
        : []
    };

    // Send the formatted 'payload' instead of the raw form value
    this.hospitalizationService.addReport(this.hospitalizationId, payload).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Report Saved!',
          text: 'The medical report has been attached to the patient record.',
          timer: 2000,
          showConfirmButton: false
        }).then(() => {
          this.router.navigate(['/hospitalization']);
        });
      },
      error: (err) => {
        console.error('Report Error:', err);
        Swal.fire('Error', 'Failed to save the medical report.', 'error');
      }

    });
    // Inside onSubmit(), after creating the `payload`...

    if (this.reportIdToEdit) {
      // EDIT MODE
      this.hospitalizationService.updateReport(this.hospitalizationId, this.reportIdToEdit, payload).subscribe({
        next: () => {
          Swal.fire('Updated!', 'Medical report updated.', 'success').then(() => {
            this.router.navigate(['/hospitalization/details', this.hospitalizationId]);
          });
        }
      });
    } else {
      // ADD MODE (Your existing code)
      this.hospitalizationService.addReport(this.hospitalizationId, payload).subscribe({
        next: () => {
          Swal.fire('Saved!', 'New report added.', 'success').then(() => {
            this.router.navigate(['/hospitalization/details', this.hospitalizationId]);
          });
        }
      });
    }
  }}
