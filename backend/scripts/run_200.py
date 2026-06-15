import random, json
from fastapi.testclient import TestClient
from app.main import app
from app.schemas import BenefitsResponse

SEED=42
CATEGORIES=['benefits','pay','compensation','medical']
KNOWN=['20001','22101','90210','77001','24153','10001','60601','33101','98101','20002']

def gen(n=200):
    r=random.Random(SEED)
    c=[]
    for i in range(int(n*0.8)):
        c.append((i+1,f"{r.randint(10000,99999):05d}",r.choice(CATEGORIES),r.choice([0,1]),r.choice([0,1]),r.choice([0,1]),r.choice([0,1])))
    extra=KNOWN*4
    for i,z in enumerate(extra[:max(0,n-len(c))]):
        r2=random.Random(SEED+1000+i)
        c.append((len(c)+1,z,r2.choice(CATEGORIES),r2.choice([0,1]),r2.choice([0,1]),r2.choice([0,1]),r2.choice([0,1])))
    return c[:n]

def tags(case):
    t=[]
    if case[3]: t.append('veteran')
    if case[4]: t.append('disabled')
    if case[5]: t.append('low_income')
    if case[6]: t.append('unemployed')
    return t

client=TestClient(app)
cases=gen(200)
metrics={'http_200':0,'schema':0,'known_state':0,'unknown_state':0,'total_programs':0,'hud_catalog':0}
failures=[]
hud_li=0
all_pass=0

for case in cases:
    idx,zip_code,cat,v,d,li,u=case
    r=client.get('/v1/benefits',params={'zip':zip_code,'category':cat,'veteran':bool(v),'disabled':bool(d),'low_income':bool(li),'unemployed':bool(u)})
    if r.status_code!=200:
        failures.append({'case':idx,'zip':zip_code,'err':f'HTTP {r.status_code}'})
        continue
    metrics['http_200']+=1
    data=BenefitsResponse.model_validate(r.json())
    metrics['schema']+=1
    tgs=tags(case)
    cf=[]
    if not all(p.category==cat for p in data.programs): cf.append('category')
    if tgs and not all(set(p.tags).intersection(tgs) for p in data.programs): cf.append('tag')
    if data.location.state not in ('US',''):
        metrics['known_state']+=1
        if not all('ALL' in p.states or data.location.state in p.states for p in data.programs): cf.append('state')
    else:
        metrics['unknown_state']+=1
    if not all(l.url.startswith('https://') for l in data.service_links): cf.append('links')
    if li and cat=='benefits' and not tgs:
        hud_li+=1
        ids={p.id for p in data.programs}
        if not ids.intersection({'hud-section-8','hud-public-housing'}): cf.append('hud_catalog')
        else: metrics['hud_catalog']+=1
    metrics['total_programs']+=len(data.programs)
    if not cf: all_pass+=1
    else: failures.append({'case':idx,'zip':zip_code,'err':','.join(cf)})

rel=all_pass/200*100
print('=== 200-ITERATION RELIABILITY REPORT ===')
print(f'Passed: {all_pass}/200 ({rel:.1f}%)')
print(f'HTTP 200: {metrics["http_200"]}/200')
print(f'Known state ZIPs: {metrics["known_state"]}/200')
print(f'Unknown ZIPs: {metrics["unknown_state"]}/200')
print(f'Avg programs/response: {metrics["total_programs"]/200:.1f}')
print(f'HUD catalog (low_income+benefits): {metrics["hud_catalog"]}/{hud_li}')
print(f'Failures: {len(failures)}')
