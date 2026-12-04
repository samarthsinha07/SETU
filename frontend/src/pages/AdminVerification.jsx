import { useState, useEffect } from 'react';
import { adminAPI } from '../services/api';
import { PageHeader, EmptyState } from '../components/UIComponents';
import { FileCheck, CheckCircle, XCircle, Building, Briefcase } from 'lucide-react';

export default function AdminVerification() {
  const [pendingOpps, setPendingOpps] = useState([]);
  const [pendingCompanies, setPendingCompanies] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchPending = async () => {
    try {
      const [opportunities, companies] = await Promise.all([
        adminAPI.getPendingOpportunities(),
        adminAPI.getPendingCompanies(),
      ]);
      setPendingOpps(opportunities.data.data || []);
      setPendingCompanies(companies.data.data || []);
    } catch (err) {
      console.error('Failed to fetch verification queues:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { fetchPending(); }, []);

  const handleVerifyOpportunity = async (oppId, status) => {
    try {
      await adminAPI.verifyOpportunity(oppId, status);
      await fetchPending();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update opportunity verification. Verify the company first if you are publishing.');
    }
  };

  const handleVerifyCompany = async (companyId, verified) => {
    try {
      await adminAPI.verifyCompany(companyId, verified);
      await fetchPending();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update company verification.');
    }
  };

  if (loading) return <div className="text-center" style={{ padding: 80 }}><p className="body-md">Loading verification queue...</p></div>;

  return (
    <div className="flex flex-col gap-8">
      <PageHeader title="Verification Queue" subtitle="Review company profiles before publishing their job listings." />

      <section className="flex flex-col gap-4">
        <h2 className="heading-md flex items-center gap-2"><Building size={20} /> Company Reviews</h2>
        {pendingCompanies.length === 0 ? (
          <EmptyState icon={<Building />} title="No Pending Companies" message="All submitted company profiles have been reviewed." />
        ) : pendingCompanies.map((company) => (
          <div key={company.id} className="card flex items-center justify-between gap-4">
            <div>
              <h3 className="heading-sm">{company.name}</h3>
              <p className="body-sm">{company.domain} · {company.industry}</p>
              {company.website && <a className="body-sm" href={company.website} target="_blank" rel="noreferrer">{company.website}</a>}
            </div>
            <button className="btn btn-success btn-sm" onClick={() => handleVerifyCompany(company.id, true)}>
              <CheckCircle size={14} /> Verify Company
            </button>
          </div>
        ))}
      </section>

      <section className="flex flex-col gap-4">
        <h2 className="heading-md flex items-center gap-2"><Briefcase size={20} /> Opportunity Reviews</h2>
        {pendingOpps.length === 0 ? (
          <EmptyState icon={<FileCheck />} title="No Pending Opportunities" message="There are no job listings waiting for review." />
        ) : pendingOpps.map((opp) => (
          <div key={opp.id} className="card flex items-center justify-between gap-4">
            <div>
              <div className="flex items-center gap-3" style={{ marginBottom: 6 }}>
                <span className="badge badge-warning">PENDING VERIFICATION</span>
                <span className="badge badge-primary">{opp.opportunityType}</span>
              </div>
              <h3 className="heading-sm">{opp.title}</h3>
              <p className="body-sm">{opp.companyName} · {opp.location} · {opp.salaryPackage}</p>
              <p className="body-sm text-muted" style={{ marginTop: 8 }}>{opp.description}</p>
            </div>
            <div className="flex gap-2">
              <button className="btn btn-danger btn-sm" onClick={() => handleVerifyOpportunity(opp.id, 'EXPIRED')}>
                <XCircle size={14} /> Reject Listing
              </button>
              <button className="btn btn-success btn-sm" onClick={() => handleVerifyOpportunity(opp.id, 'PUBLISHED')}>
                <CheckCircle size={14} /> Approve & Publish
              </button>
            </div>
          </div>
        ))}
      </section>
    </div>
  );
}
