<?php
require_once __DIR__.'/db.php';
require_once __DIR__.'/auth_guard.php';
require_once __DIR__.'/hr_core.php';

$me=require_login($pdo);
$action=$_GET['action']??'mine';
$method=$_SERVER['REQUEST_METHOD'];

function bank_fields(array $input): array {
    $name=trim((string)($input['bank_name']??''));
    $account=trim((string)($input['bank_account']??''));
    if($name==='' || hr_length($name)>100 || preg_match('/[\x00-\x1F\x7F]/u',$name))
        err('Ten ngan hang phai co 1-100 ky tu hop le',422);
    if(!preg_match('/^[0-9]{6,34}$/D',$account))
        err('So tai khoan phai gom 6-34 chu so',422);
    return [$name,$account];
}

if($action==='mine' && $method==='GET'){
    $st=$pdo->prepare('SELECT e.bank_name,e.bank_account,r.bank_name AS requested_bank_name,
        r.bank_account AS requested_bank_account,r.status,r.version,r.requested_at,
        r.reviewed_at,r.review_note
        FROM employees e LEFT JOIN employee_bank_requests r ON r.employee_id=e.id WHERE e.id=?');
    $st->execute([(int)$me['id']]);
    out($st->fetch(PDO::FETCH_ASSOC));
}
if($action==='submit' && $method==='POST'){
    $input=body();[$name,$account]=bank_fields($input);
    try{
        $pdo->beginTransaction();
        $st=$pdo->prepare('SELECT bank_name,bank_account FROM employees WHERE id=? FOR UPDATE');
        $st->execute([(int)$me['id']]);$current=$st->fetch(PDO::FETCH_ASSOC);
        if(!$current)throw new DomainException('Khong tim thay nhan vien',404);
        $st=$pdo->prepare('SELECT bank_name,bank_account,status,version FROM employee_bank_requests WHERE employee_id=? FOR UPDATE');
        $st->execute([(int)$me['id']]);$existing=$st->fetch(PDO::FETCH_ASSOC);
        if($existing && $existing['status']==='pending')
            throw new DomainException('Yeu cau ngan hang dang cho HR duyet',409);
        if($name===$current['bank_name'] && $account===$current['bank_account'])
            throw new DomainException('Thong tin ngan hang da co hieu luc',409);
        if($existing){
            $pdo->prepare("UPDATE employee_bank_requests SET bank_name=?,bank_account=?,status='pending',
                version=version+1,requested_at=NOW(),reviewed_by=NULL,reviewed_at=NULL,review_note=NULL
                WHERE employee_id=?")->execute([$name,$account,(int)$me['id']]);
        }else{
            $pdo->prepare("INSERT INTO employee_bank_requests(employee_id,bank_name,bank_account,status)
                VALUES(?,?,?,'pending')")->execute([(int)$me['id'],$name,$account]);
        }
        hr_record_history($pdo,(int)$me['id'],(int)$me['id'],'employee.bank.submitted',
            $existing?['status'=>$existing['status'],'bank_name'=>$existing['bank_name'],'bank_account'=>$existing['bank_account']]:null,
            ['bank_name'=>$name,'bank_account'=>$account,'status'=>'pending']);
        $pdo->commit();out(['status'=>'pending']);
    }catch(DomainException $e){if($pdo->inTransaction())$pdo->rollBack();err($e->getMessage(),$e->getCode());}
    catch(Throwable $e){if($pdo->inTransaction())$pdo->rollBack();err('Khong gui duoc thong tin ngan hang',500);}
}
if($action==='pending' && $method==='GET'){
    if(!hr_employee_actor($me))err('Chi HR duoc xem yeu cau ngan hang',403);
    $st=$pdo->query("SELECT r.employee_id,e.full_name,e.username,d.name AS department_name,
        r.bank_name,r.bank_account,r.version,r.requested_at,e.bank_name AS current_bank_name,
        e.bank_account AS current_bank_account FROM employee_bank_requests r
        JOIN employees e ON e.id=r.employee_id LEFT JOIN departments d ON d.id=e.department_id
        WHERE r.status='pending' ORDER BY r.requested_at ASC,r.employee_id ASC");
    out($st->fetchAll(PDO::FETCH_ASSOC));
}
if($action==='review' && $method==='POST'){
    if(!hr_employee_actor($me))err('Chi HR duoc duyet thong tin ngan hang',403);
    $input=body();$employeeId=(int)($input['employee_id']??0);
    $version=(int)($input['version']??0);$decision=(string)($input['decision']??'');
    $note=trim((string)($input['review_note']??''));
    if($employeeId<=0||$version<=0||!in_array($decision,['approved','rejected'],true))err('Yeu cau khong hop le',422);
    if($employeeId===(int)$me['id'])err('HR khong duoc tu duyet thong tin ngan hang',403);
    if(hr_length($note)>500 || ($decision==='rejected' && $note===''))err('Can ghi ly do tu choi (toi da 500 ky tu)',422);
    try{
        $pdo->beginTransaction();
        $st=$pdo->prepare('SELECT bank_name,bank_account FROM employees WHERE id=? FOR UPDATE');
        $st->execute([$employeeId]);$current=$st->fetch(PDO::FETCH_ASSOC);
        if(!$current)throw new DomainException('Khong tim thay nhan vien',404);
        $st=$pdo->prepare('SELECT * FROM employee_bank_requests WHERE employee_id=? FOR UPDATE');
        $st->execute([$employeeId]);$request=$st->fetch(PDO::FETCH_ASSOC);
        if(!$request || $request['status']!=='pending' || (int)$request['version']!==$version)
            throw new DomainException('Yeu cau da thay doi hoac duoc xu ly',409);
        if($decision==='approved'){
            $pdo->prepare('UPDATE employees SET bank_name=?,bank_account=? WHERE id=?')
                ->execute([$request['bank_name'],$request['bank_account'],$employeeId]);
        }
        $pdo->prepare('UPDATE employee_bank_requests SET status=?,reviewed_by=?,reviewed_at=NOW(),review_note=? WHERE employee_id=?')
            ->execute([$decision,(int)$me['id'],$note?:null,$employeeId]);
        hr_record_history($pdo,(int)$me['id'],$employeeId,'employee.bank.reviewed',
            ['bank_name'=>$current['bank_name'],'bank_account'=>$current['bank_account']],
            ['bank_name'=>$request['bank_name'],'bank_account'=>$request['bank_account'],
                'decision'=>$decision,'review_note'=>$note?:null]);
        $pdo->commit();out(['status'=>$decision]);
    }catch(DomainException $e){if($pdo->inTransaction())$pdo->rollBack();err($e->getMessage(),$e->getCode());}
    catch(Throwable $e){if($pdo->inTransaction())$pdo->rollBack();err('Khong xu ly duoc yeu cau ngan hang',500);}
}
err('Unknown bank accounts action',404);
